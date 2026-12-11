package org.irisquietfan.app;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;
import android.util.Log;

import org.json.JSONObject;

public class JmgoBridge {
    private static final String TAG = "JmgoBridge";

    private static final String HIPPO_PACKAGE = "com.jmgo.hippo";
    private static final String HIPPO_ACTION = "action.jmgo.middleware.service";

    private static final String SYS_DESCRIPTOR = "com.jmgo.middleware.service.IJmGOSystemService";
    private static final int TX_GET_DLP_MANAGER_SERVICE = 5;

    private static final String DLP_DESCRIPTOR = "com.jmgo.middleware.dlp.IJmGODlpManagerService";
    private static final int TX_SET = 1;
    private static final int TX_GET = 2;
    private static final int TX_GET_STRING = 4;
    private static final int TX_SET_ARRAY = 5;
    private static final int TX_GET_ARRAY = 6;

    public static final int KEY_FAN_MODE = 112;
    public static final int KEY_FAN_DUTY = 167;
    public static final int KEY_SYSTEM_TEMPS = 261;

    public static final int FAN_MODE_AUTO = 0;
    public static final int FAN_MODE_ECO_MANUAL = 2;

    public static class TempSnapshot {
        public final double dmd;
        public final double laser1;
        public final double laser2;
        public final double laser3;
        public final double laser4;
        public final boolean hasLaser4;
        public final double camera;
        public final boolean hasCamera;
        public final double maxLaser;
        public final boolean valid;

        public TempSnapshot(double dmd, double l1, double l2, double l3,
                            double l4, boolean hasL4, double cam, boolean hasCam, boolean valid) {
            this.dmd = dmd;
            this.laser1 = l1;
            this.laser2 = l2;
            this.laser3 = l3;
            this.laser4 = l4;
            this.hasLaser4 = hasL4;
            this.camera = cam;
            this.hasCamera = hasCam;
            double m = Math.max(l1, Math.max(l2, l3));
            this.maxLaser = hasL4 ? Math.max(m, l4) : m;
            this.valid = valid;
        }

        public static TempSnapshot invalid() {
            return new TempSnapshot(-999, -999, -999, -999, -999, false, -999, false, false);
        }
    }

    public interface ConnectionListener {
        void onConnectionChanged(boolean connected, String error);
    }

    private final Context appContext;
    private final ConnectionListener listener;
    private volatile IBinder dlpBinder;
    private volatile boolean bound = false;
    private volatile String lastError = "";

    private final ServiceConnection conn = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            try {
                IBinder dlp = fetchDlpBinder(service);
                if (dlp != null) {
                    dlpBinder = dlp;
                    lastError = "";
                    Log.i(TAG, "Connected to JmGODlpManagerService");
                    if (listener != null) listener.onConnectionChanged(true, "");
                } else {
                    lastError = "DLP binder null";
                    Log.e(TAG, "getDlpManagerService returned null");
                    if (listener != null) listener.onConnectionChanged(false, lastError);
                }
            } catch (Throwable t) {
                lastError = t.getClass().getSimpleName() + ": " + t.getMessage();
                Log.e(TAG, "Failed to obtain DLP binder", t);
                if (listener != null) listener.onConnectionChanged(false, lastError);
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            dlpBinder = null;
            lastError = "Disconnected";
            Log.w(TAG, "Disconnected from middleware LocalService");
            if (listener != null) listener.onConnectionChanged(false, lastError);
        }
    };

    public JmgoBridge(Context context, ConnectionListener listener) {
        this.appContext = context.getApplicationContext();
        this.listener = listener;
    }

    public synchronized void connect() {
        if (bound && dlpBinder != null && dlpBinder.isBinderAlive()) {
            return;
        }
        try {
            Intent intent = new Intent(HIPPO_ACTION);
            intent.setPackage(HIPPO_PACKAGE);
            boolean ok = appContext.bindService(intent, conn, Context.BIND_AUTO_CREATE);
            bound = ok;
            if (!ok) {
                lastError = "bindService failed";
                Log.e(TAG, "bindService returned false");
                if (listener != null) listener.onConnectionChanged(false, lastError);
            }
        } catch (Throwable t) {
            lastError = t.getClass().getSimpleName() + ": " + t.getMessage();
            Log.e(TAG, "bindService exception", t);
            if (listener != null) listener.onConnectionChanged(false, lastError);
        }
    }

    public synchronized void disconnect() {
        if (bound) {
            try {
                appContext.unbindService(conn);
            } catch (Throwable ignored) {
            }
            bound = false;
        }
        dlpBinder = null;
    }

    public boolean isConnected() {
        IBinder b = dlpBinder;
        return b != null && b.isBinderAlive();
    }

    public String getLastError() {
        return lastError;
    }

    private IBinder fetchDlpBinder(IBinder sysBinder) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(SYS_DESCRIPTOR);
            sysBinder.transact(TX_GET_DLP_MANAGER_SERVICE, data, reply, 0);
            reply.readException();
            return reply.readStrongBinder();
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    public int setInt(int key, int value) {
        IBinder b = dlpBinder;
        if (b == null) return -1;
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DLP_DESCRIPTOR);
            data.writeInt(key);
            data.writeInt(value);
            b.transact(TX_SET, data, reply, 0);
            reply.readException();
            return reply.readInt();
        } catch (Throwable t) {
            lastError = "setInt(" + key + "): " + t.getMessage();
            Log.e(TAG, lastError, t);
            return -1;
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    public int getInt(int key) {
        IBinder b = dlpBinder;
        if (b == null) return -1;
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DLP_DESCRIPTOR);
            data.writeInt(key);
            b.transact(TX_GET, data, reply, 0);
            reply.readException();
            return reply.readInt();
        } catch (Throwable t) {
            lastError = "getInt(" + key + "): " + t.getMessage();
            Log.e(TAG, lastError, t);
            return -1;
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    public String getString(int key) {
        IBinder b = dlpBinder;
        if (b == null) return null;
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DLP_DESCRIPTOR);
            data.writeInt(key);
            b.transact(TX_GET_STRING, data, reply, 0);
            reply.readException();
            return reply.readString();
        } catch (Throwable t) {
            lastError = "getString(" + key + "): " + t.getMessage();
            Log.e(TAG, lastError, t);
            return null;
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    public int setIntArray(int key, int[] values) {
        IBinder b = dlpBinder;
        if (b == null) return -1;
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DLP_DESCRIPTOR);
            data.writeInt(key);
            data.writeIntArray(values);
            b.transact(TX_SET_ARRAY, data, reply, 0);
            reply.readException();
            return reply.readInt();
        } catch (Throwable t) {
            lastError = "setIntArray(" + key + "): " + t.getMessage();
            Log.e(TAG, lastError, t);
            return -1;
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    public int[] getIntArray(int key) {
        IBinder b = dlpBinder;
        if (b == null) return null;
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DLP_DESCRIPTOR);
            data.writeInt(key);
            b.transact(TX_GET_ARRAY, data, reply, 0);
            reply.readException();
            return reply.createIntArray();
        } catch (Throwable t) {
            lastError = "getIntArray(" + key + "): " + t.getMessage();
            Log.e(TAG, lastError, t);
            return null;
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    public TempSnapshot readTemperatures() {
        String raw = getString(KEY_SYSTEM_TEMPS);
        if (raw == null || raw.isEmpty()) {
            return TempSnapshot.invalid();
        }
        try {
            JSONObject obj = new JSONObject(raw);
            double dmd = parseTemp(obj, "dmd_temperatures");
            double l1 = parseTemp(obj, "laser1_temperatures");
            double l2 = parseTemp(obj, "laser2_temperatures");
            double l3 = parseTemp(obj, "laser3_temperatures");
            double l4 = parseTemp(obj, "laser4_temperatures");
            double cam = parseTemp(obj, "camera_temperatures");
            boolean hasL4 = isSaneTemp(l4);
            boolean hasCam = isSaneTemp(cam);
            boolean ok = isSaneTemp(dmd) && isSaneTemp(l1) && isSaneTemp(l2) && isSaneTemp(l3);
            return new TempSnapshot(dmd, l1, l2, l3, l4, hasL4, cam, hasCam, ok);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to parse temperature JSON: " + raw, t);
            return TempSnapshot.invalid();
        }
    }

    private static double parseTemp(JSONObject obj, String key) {
        try {
            String s = obj.optString(key, "-999");
            if (s == null || s.isEmpty()) return -999;
            return Double.parseDouble(s);
        } catch (Throwable t) {
            return -999;
        }
    }

    private static boolean isSaneTemp(double t) {
        return !Double.isNaN(t) && t > 5.0 && t < 95.0;
    }

    public int[] readFanDuty() {
        return getIntArray(KEY_FAN_DUTY);
    }

    public int readFanMode() {
        return getInt(KEY_FAN_MODE);
    }

    public boolean restoreJmgoAuto() {
        return setInt(KEY_FAN_MODE, FAN_MODE_AUTO) >= 0;
    }

    public boolean setCustomFanDuty(int fan1, int fan2) {
        int clamped1 = Math.max(20, Math.min(100, fan1));
        int clamped2 = Math.max(25, Math.min(100, fan2));
        int curMode = getInt(KEY_FAN_MODE);
        if (curMode != FAN_MODE_ECO_MANUAL) {
            if (setInt(KEY_FAN_MODE, FAN_MODE_ECO_MANUAL) < 0) {
                return false;
            }
        }
        return setIntArray(KEY_FAN_DUTY, new int[]{clamped1, clamped2}) >= 0;
    }
}
