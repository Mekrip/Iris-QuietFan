package org.irisquietfan.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.SystemClock;
import android.util.Log;

public class FanControlService extends Service {
    private static final String TAG = "FanControlService";
    private static final String CHANNEL_ID = "iris_quietfan_channel";
    private static final int NOTIF_ID = 1001;

    private static final long POLL_INTERVAL_MS = 3000L;
    private static final long FAST_POLL_MS = 1000L;
    private static final int FAST_COOL_DUTY = 90;

    public static final String ACTION_START = "org.irisquietfan.ACTION_START";
    public static final String ACTION_REFRESH = "org.irisquietfan.ACTION_REFRESH";
    public static final String ACTION_FAST_COOL = "org.irisquietfan.ACTION_FAST_COOL";
    public static final String ACTION_STOP_FAST_COOL = "org.irisquietfan.ACTION_STOP_FAST_COOL";
    public static final String EXTRA_DELAY_SEC = "extra_delay_sec";
    public static final String EXTRA_DURATION_SEC = "extra_duration_sec";

    public static final int STATE_OFF = 0;
    public static final int STATE_CONNECTING = 1;
    public static final int STATE_QUIET_ACTIVE = 2;
    public static final int STATE_SAFETY_HANDOFF = 3;
    public static final int STATE_STANDBY_PAUSED = 4;
    public static final int STATE_FAN_TEST = 5;
    public static final int STATE_STARTUP_DELAY = 6;
    public static final int STATE_FAST_COOL = 7;

    private static volatile long testUntilElapsedMs = 0L;
    private static volatile String activeTestLabel = "";
    private static volatile long fastCoolUntilElapsedMs = 0L;
    private static volatile long startupDelayUntilElapsedMs = 0L;

    public static void beginTestPause(long durationMs, String label) {
        activeTestLabel = label;
        testUntilElapsedMs = SystemClock.elapsedRealtime() + durationMs;
    }

    public static void endTestPause() {
        testUntilElapsedMs = 0L;
        activeTestLabel = "";
    }

    public static boolean isTestActive() {
        return SystemClock.elapsedRealtime() < testUntilElapsedMs;
    }

    public static String getActiveTestLabel() {
        return activeTestLabel;
    }

    public static boolean isFastCoolActive() {
        return SystemClock.elapsedRealtime() < fastCoolUntilElapsedMs;
    }

    public static int getFastCoolRemainingSec() {
        long rem = fastCoolUntilElapsedMs - SystemClock.elapsedRealtime();
        return rem > 0 ? (int) ((rem + 999L) / 1000L) : 0;
    }

    public static int getStartupDelayRemainingSec() {
        long rem = startupDelayUntilElapsedMs - SystemClock.elapsedRealtime();
        return rem > 0 ? (int) ((rem + 999L) / 1000L) : 0;
    }

    public static class Status {
        public final int state;
        public final String message;
        public final JmgoBridge.TempSnapshot temps;
        public final int fan1;
        public final int fan2;
        public final int jmgoMode;
        public final int tier;
        public final boolean connected;

        public Status(int state, String message, JmgoBridge.TempSnapshot temps,
                      int fan1, int fan2, int jmgoMode, int tier, boolean connected) {
            this.state = state;
            this.message = message;
            this.temps = temps;
            this.fan1 = fan1;
            this.fan2 = fan2;
            this.jmgoMode = jmgoMode;
            this.tier = tier;
            this.connected = connected;
        }
    }

    public static volatile boolean isRunning = false;
    public static volatile Status lastStatus = new Status(
            STATE_OFF, "", JmgoBridge.TempSnapshot.invalid(), -1, -1, 0, -1, false);

    private JmgoBridge bridge;
    private HandlerThread workerThread;
    private Handler workerHandler;

    private int currentTier = FanCurve.TIER_QUIET;
    private int consecutiveFailures = 0;
    private volatile boolean standbyPaused = false;

    private final BroadcastReceiver powerReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null) return;
            String action = intent.getAction();
            if (Intent.ACTION_SCREEN_OFF.equals(action) || Intent.ACTION_SHUTDOWN.equals(action)) {
                Log.i(TAG, "Screen off / shutdown -> handing control back to stock Auto/PID");
                standbyPaused = true;
                fastCoolUntilElapsedMs = 0L;
                startupDelayUntilElapsedMs = 0L;
                if (workerHandler != null) {
                    workerHandler.post(() -> {
                        if (bridge != null && bridge.isConnected()) {
                            bridge.restoreJmgoAuto();
                        }
                        String lang = Strings.resolveLang(FanControlService.this);
                        lastStatus = new Status(STATE_STANDBY_PAUSED,
                                Strings.svcStatusStandby(lang),
                                lastStatus.temps, -1, -1, 0, FanCurve.TIER_HANDOFF,
                                bridge != null && bridge.isConnected());
                        if (!FanPrefs.isEnabled(FanControlService.this)) {
                            stopSelf();
                        }
                    });
                }
            } else if (Intent.ACTION_SCREEN_ON.equals(action)) {
                Log.i(TAG, "Screen on -> resuming monitoring");
                standbyPaused = false;
                currentTier = FanCurve.TIER_QUIET;
                int delaySec = FanPrefs.getAutostartDelaySec(FanControlService.this);
                if (delaySec > 0) {
                    startupDelayUntilElapsedMs = SystemClock.elapsedRealtime() + delaySec * 1000L;
                    if (workerHandler != null) {
                        workerHandler.removeCallbacks(pollTask);
                        workerHandler.postDelayed(pollTask, 1000L);
                    }
                } else {
                    startupDelayUntilElapsedMs = 0L;
                    if (workerHandler != null) {
                        workerHandler.removeCallbacks(pollTask);
                        workerHandler.postDelayed(pollTask, 5000L);
                    }
                }
            }
        }
    };

    private final Runnable pollTask = new Runnable() {
        @Override
        public void run() {
            if (!isRunning) return;
            try {
                tick();
            } catch (Throwable t) {
                Log.e(TAG, "Unexpected error in fan control loop", t);
                safeHandoff(Strings.svcStatusControlError(Strings.resolveLang(FanControlService.this)));
            }
            if (isRunning && workerHandler != null) {
                long nextMs = (isFastCoolActive() || getStartupDelayRemainingSec() > 0)
                        ? FAST_POLL_MS : POLL_INTERVAL_MS;
                workerHandler.postDelayed(this, nextMs);
            }
        }
    };

    public static void start(Context ctx) {
        startWithDelay(ctx, 0);
    }

    public static void startWithDelay(Context ctx, int delaySec) {
        Intent i = new Intent(ctx.getApplicationContext(), FanControlService.class);
        i.setAction(ACTION_START);
        i.putExtra(EXTRA_DELAY_SEC, Math.max(0, delaySec));
        launchService(ctx, i);
    }

    public static void refreshNow(Context ctx) {
        if (!isRunning) return;
        Intent i = new Intent(ctx.getApplicationContext(), FanControlService.class);
        i.setAction(ACTION_REFRESH);
        launchService(ctx, i);
    }

    public static void startFastCool(Context ctx, int durationSec) {
        Intent i = new Intent(ctx.getApplicationContext(), FanControlService.class);
        i.setAction(ACTION_FAST_COOL);
        i.putExtra(EXTRA_DURATION_SEC, Math.max(30, Math.min(300, durationSec)));
        launchService(ctx, i);
    }

    public static void stopFastCool(Context ctx) {
        fastCoolUntilElapsedMs = 0L;
        if (!isRunning) return;
        Intent i = new Intent(ctx.getApplicationContext(), FanControlService.class);
        i.setAction(ACTION_STOP_FAST_COOL);
        launchService(ctx, i);
    }

    public static void stop(Context ctx) {
        fastCoolUntilElapsedMs = 0L;
        startupDelayUntilElapsedMs = 0L;
        Intent i = new Intent(ctx.getApplicationContext(), FanControlService.class);
        ctx.getApplicationContext().stopService(i);
    }

    private static void launchService(Context ctx, Intent i) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ctx.getApplicationContext().startForegroundService(i);
        } else {
            ctx.getApplicationContext().startService(i);
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        isRunning = true;
        String lang = Strings.resolveLang(this);
        createNotificationChannel(lang);
        Notification notif = buildNotification(Strings.connecting(lang));
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NOTIF_ID, notif);
        }

        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_SCREEN_OFF);
        filter.addAction(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_SHUTDOWN);
        registerReceiver(powerReceiver, filter);

        workerThread = new HandlerThread("QuietFanWorker");
        workerThread.start();
        workerHandler = new Handler(workerThread.getLooper());

        bridge = new JmgoBridge(this, (connected, error) -> {
            if (connected) {
                Log.i(TAG, "Bridge connected, triggering tick");
                if (workerHandler != null) {
                    workerHandler.removeCallbacks(pollTask);
                    workerHandler.post(pollTask);
                }
            } else {
                String l = Strings.resolveLang(FanControlService.this);
                lastStatus = new Status(STATE_CONNECTING,
                        Strings.notConnected(l, error),
                        lastStatus.temps, -1, -1, -1, -1, false);
            }
        });
        bridge.connect();
        workerHandler.postDelayed(pollTask, 800L);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent != null ? intent.getAction() : ACTION_START;

        if (ACTION_FAST_COOL.equals(action)) {
            int dur = intent.getIntExtra(EXTRA_DURATION_SEC, 180);
            fastCoolUntilElapsedMs = SystemClock.elapsedRealtime() + dur * 1000L;
            startupDelayUntilElapsedMs = 0L;
            standbyPaused = false;
        } else if (ACTION_STOP_FAST_COOL.equals(action)) {
            fastCoolUntilElapsedMs = 0L;
            if (!FanPrefs.isEnabled(this)) {
                stopSelf();
                return START_NOT_STICKY;
            }
        } else if (ACTION_START.equals(action)) {
            int delaySec = intent != null ? intent.getIntExtra(EXTRA_DELAY_SEC, 0) : 0;
            if (delaySec > 0) {
                startupDelayUntilElapsedMs = SystemClock.elapsedRealtime() + delaySec * 1000L;
            } else {
                startupDelayUntilElapsedMs = 0L;
            }
            standbyPaused = false;
            currentTier = FanCurve.TIER_QUIET;
        } else if (ACTION_REFRESH.equals(action)) {
            currentTier = FanCurve.TIER_QUIET;
        }

        if (workerHandler != null) {
            workerHandler.removeCallbacks(pollTask);
            workerHandler.post(pollTask);
        }
        return FanPrefs.isEnabled(this) ? START_STICKY : START_NOT_STICKY;
    }

    private void tick() {
        if (standbyPaused) return;
        String lang = Strings.resolveLang(this);

        if (isTestActive()) {
            if (bridge != null && bridge.isConnected()) {
                JmgoBridge.TempSnapshot temps = bridge.readTemperatures();
                int[] actualDuty = bridge.readFanDuty();
                int f1 = (actualDuty != null && actualDuty.length >= 1) ? actualDuty[0] : -1;
                int f2 = (actualDuty != null && actualDuty.length >= 2) ? actualDuty[1] : -1;
                lastStatus = new Status(STATE_FAN_TEST, activeTestLabel,
                        temps, f1, f2, bridge.readFanMode(), -1, true);
            }
            return;
        }

        if (bridge == null || !bridge.isConnected()) {
            if (bridge != null) bridge.connect();
            lastStatus = new Status(STATE_CONNECTING,
                    Strings.connecting(lang),
                    JmgoBridge.TempSnapshot.invalid(), -1, -1, -1, -1, false);
            return;
        }

        // 1) Fast Cooling Mode (runs at 70%/70% for configured countdown, then restores)
        int fcRem = getFastCoolRemainingSec();
        if (fcRem > 0) {
            JmgoBridge.TempSnapshot temps = bridge.readTemperatures();
            bridge.setCustomFanDuty(FAST_COOL_DUTY, FAST_COOL_DUTY);
            int[] actualDuty = bridge.readFanDuty();
            int f1 = (actualDuty != null && actualDuty.length >= 1) ? actualDuty[0] : FAST_COOL_DUTY;
            int f2 = (actualDuty != null && actualDuty.length >= 2) ? actualDuty[1] : FAST_COOL_DUTY;
            String msg = Strings.svcStatusFastCool(lang, fcRem);
            lastStatus = new Status(STATE_FAST_COOL, msg, temps, f1, f2, bridge.readFanMode(), -1, true);
            updateNotification(msg);
            return;
        }

        // If Fast Cooling just ended and main QuietFan control is disabled, restore stock Auto & stop
        if (!FanPrefs.isEnabled(this)) {
            bridge.restoreJmgoAuto();
            stopSelf();
            return;
        }

        // 2) Startup Warmup Delay (keeps JMGO Stock Auto active until countdown reaches 0)
        int delayRem = getStartupDelayRemainingSec();
        if (delayRem > 0) {
            bridge.restoreJmgoAuto();
            JmgoBridge.TempSnapshot temps = bridge.readTemperatures();
            int[] actualDuty = bridge.readFanDuty();
            int f1 = (actualDuty != null && actualDuty.length >= 1) ? actualDuty[0] : -1;
            int f2 = (actualDuty != null && actualDuty.length >= 2) ? actualDuty[1] : -1;
            String msg = Strings.svcStatusStartupDelay(lang, delayRem);
            lastStatus = new Status(STATE_STARTUP_DELAY, msg, temps, f1, f2, bridge.readFanMode(), -1, true);
            updateNotification(msg);
            return;
        }

        // 3) Normal Thermal Curve Control
        JmgoBridge.TempSnapshot temps = bridge.readTemperatures();
        if (!temps.valid) {
            consecutiveFailures++;
            Log.w(TAG, "Invalid temperature reading (" + consecutiveFailures + ")");
            if (consecutiveFailures >= 2) {
                safeHandoff(Strings.svcStatusSensorError(lang));
            }
            return;
        }
        consecutiveFailures = 0;

        FanCurve curve = FanCurve.forContext(this);
        int nextTier = curve.computeNextTier(currentTier, temps.maxLaser, temps.dmd);
        currentTier = nextTier;

        int state;
        String msg;
        if (nextTier >= FanCurve.TIER_HANDOFF) {
            bridge.restoreJmgoAuto();
            state = STATE_SAFETY_HANDOFF;
            msg = Strings.svcStatusWarmHandoff(lang, temps.maxLaser, temps.dmd);
        } else {
            int[] target = curve.dutyForTier(nextTier);
            boolean ok = bridge.setCustomFanDuty(target[0], target[1]);
            if (!ok) {
                safeHandoff(Strings.svcStatusControlError(lang));
                return;
            }
            state = STATE_QUIET_ACTIVE;
            msg = Strings.svcStatusActive(lang, nextTier, target[0], target[1], temps.maxLaser);
        }

        int[] actualDuty = bridge.readFanDuty();
        int f1 = (actualDuty != null && actualDuty.length >= 1) ? actualDuty[0] : -1;
        int f2 = (actualDuty != null && actualDuty.length >= 2) ? actualDuty[1] : -1;
        int mode = bridge.readFanMode();

        lastStatus = new Status(state, msg, temps, f1, f2, mode, nextTier, true);
        updateNotification(msg);
    }

    private void safeHandoff(String reason) {
        currentTier = FanCurve.TIER_HANDOFF;
        if (bridge != null && bridge.isConnected()) {
            bridge.restoreJmgoAuto();
        }
        lastStatus = new Status(STATE_SAFETY_HANDOFF, reason,
                lastStatus.temps, -1, -1, 0, FanCurve.TIER_HANDOFF,
                bridge != null && bridge.isConnected());
        updateNotification(reason);
    }

    @Override
    public void onDestroy() {
        isRunning = false;
        fastCoolUntilElapsedMs = 0L;
        startupDelayUntilElapsedMs = 0L;
        try {
            unregisterReceiver(powerReceiver);
        } catch (Throwable ignored) {
        }
        if (workerHandler != null) {
            workerHandler.removeCallbacksAndMessages(null);
        }
        if (bridge != null) {
            try {
                if (bridge.isConnected()) {
                    bridge.restoreJmgoAuto();
                    Log.i(TAG, "Restored stock Auto/PID fan mode on destroy");
                }
            } catch (Throwable t) {
                Log.e(TAG, "Error restoring stock Auto mode", t);
            }
            bridge.disconnect();
        }
        if (workerThread != null) {
            workerThread.quitSafely();
        }
        lastStatus = new Status(STATE_OFF, "",
                lastStatus.temps, -1, -1, 0, -1, false);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void createNotificationChannel(String lang) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID, Strings.notifChannelName(lang), NotificationManager.IMPORTANCE_LOW);
            ch.setDescription(Strings.notifChannelDesc(lang));
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(ch);
        }
    }

    private Notification buildNotification(String text) {
        Intent openIntent = new Intent(this, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(
                this, 0, openIntent, PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);
        return b.setContentTitle("Iris QuietFan")
                .setContentText(text)
                .setSmallIcon(R.drawable.ic_launcher)
                .setContentIntent(pi)
                .setOngoing(true)
                .build();
    }

    private void updateNotification(String text) {
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm != null) {
            nm.notify(NOTIF_ID, buildNotification(text));
        }
    }
}
