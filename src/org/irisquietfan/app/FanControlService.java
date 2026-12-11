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

    // Thermal thresholds (Celsius)
    private static final double LASER_T1_UP = 44.0;
    private static final double LASER_T1_DOWN = 42.5;
    private static final double LASER_T2_UP = 46.5;
    private static final double LASER_T2_DOWN = 45.0;
    private static final double LASER_HANDOFF_UP = 49.0;
    private static final double LASER_HANDOFF_DOWN = 46.5;

    private static final double DMD_T1_UP = 55.0;
    private static final double DMD_T2_UP = 58.0;
    private static final double DMD_HANDOFF_UP = 60.0;
    private static final double DMD_HANDOFF_DOWN = 56.0;

    public static final int STATE_OFF = 0;
    public static final int STATE_CONNECTING = 1;
    public static final int STATE_QUIET_ACTIVE = 2;
    public static final int STATE_SAFETY_HANDOFF = 3;
    public static final int STATE_STANDBY_PAUSED = 4;
    public static final int STATE_FAN_TEST = 5;

    private static volatile long testUntilElapsedMs = 0L;
    private static volatile String activeTestLabel = "";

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

    private int currentTier = 0; // 0=quiet, 1=warm, 2=hot, 3=handoff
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
                if (workerHandler != null) {
                    workerHandler.post(() -> {
                        if (bridge != null && bridge.isConnected()) {
                            bridge.restoreJmgoAuto();
                        }
                        String lang = Strings.resolveLang(FanControlService.this);
                        lastStatus = new Status(STATE_STANDBY_PAUSED,
                                Strings.svcStatusStandby(lang),
                                lastStatus.temps, -1, -1, 0, 3,
                                bridge != null && bridge.isConnected());
                    });
                }
            } else if (Intent.ACTION_SCREEN_ON.equals(action)) {
                Log.i(TAG, "Screen on -> resuming monitoring after short delay");
                standbyPaused = false;
                currentTier = 0;
                if (workerHandler != null) {
                    workerHandler.removeCallbacks(pollTask);
                    workerHandler.postDelayed(pollTask, 5000L);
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
                workerHandler.postDelayed(this, POLL_INTERVAL_MS);
            }
        }
    };

    public static void start(Context ctx) {
        Intent i = new Intent(ctx.getApplicationContext(), FanControlService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ctx.getApplicationContext().startForegroundService(i);
        } else {
            ctx.getApplicationContext().startService(i);
        }
    }

    public static void stop(Context ctx) {
        Intent i = new Intent(ctx.getApplicationContext(), FanControlService.class);
        ctx.getApplicationContext().stopService(i);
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
        workerHandler.postDelayed(pollTask, 1000L);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (workerHandler != null) {
            workerHandler.removeCallbacks(pollTask);
            workerHandler.post(pollTask);
        }
        return START_STICKY;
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

        int nextTier = computeTierWithHysteresis(currentTier, temps.maxLaser, temps.dmd);
        currentTier = nextTier;

        int state;
        String msg;
        if (nextTier >= 3) {
            bridge.restoreJmgoAuto();
            state = STATE_SAFETY_HANDOFF;
            msg = Strings.svcStatusWarmHandoff(lang, temps.maxLaser, temps.dmd);
        } else {
            int[] target = getDutyForTier(nextTier, FanPrefs.getProfile(this));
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

    private int computeTierWithHysteresis(int cur, double maxLaser, double dmd) {
        if (maxLaser >= LASER_HANDOFF_UP || dmd >= DMD_HANDOFF_UP) return 3;
        if (maxLaser >= LASER_T2_UP || dmd >= DMD_T2_UP) {
            if (cur == 3 && (maxLaser > LASER_HANDOFF_DOWN || dmd > DMD_HANDOFF_DOWN)) return 3;
            return 2;
        }
        if (maxLaser >= LASER_T1_UP || dmd >= DMD_T1_UP) {
            if (cur == 3 && (maxLaser > LASER_HANDOFF_DOWN || dmd > DMD_HANDOFF_DOWN)) return 3;
            if (cur == 2 && maxLaser > LASER_T2_DOWN) return 2;
            return 1;
        }

        if (cur == 3) {
            if (maxLaser <= LASER_HANDOFF_DOWN && dmd <= DMD_HANDOFF_DOWN) return 1;
            return 3;
        }
        if (cur == 2) {
            return (maxLaser <= LASER_T2_DOWN && dmd < DMD_T2_UP - 2.0) ? 1 : 2;
        }
        if (cur == 1) {
            return (maxLaser <= LASER_T1_DOWN && dmd < DMD_T1_UP - 2.0) ? 0 : 1;
        }
        return 0;
    }

    private int[] getDutyForTier(int tier, int profile) {
        if (tier == 0) {
            if (profile == FanPrefs.PROFILE_BALANCED) {
                return new int[]{24, 29};
            }
            return new int[]{20, 25};
        } else if (tier == 1) {
            return new int[]{25, 30};
        } else {
            return new int[]{30, 35};
        }
    }

    private void safeHandoff(String reason) {
        currentTier = 3;
        if (bridge != null && bridge.isConnected()) {
            bridge.restoreJmgoAuto();
        }
        lastStatus = new Status(STATE_SAFETY_HANDOFF, reason,
                lastStatus.temps, -1, -1, 0, 3,
                bridge != null && bridge.isConnected());
        updateNotification(reason);
    }

    @Override
    public void onDestroy() {
        isRunning = false;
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
