package org.irisquietfan.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class BootReceiver extends BroadcastReceiver {
    private static final String TAG = "QuietFanBoot";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            int delaySec = FanPrefs.getAutostartDelaySec(context);
            if (FanPrefs.isDisclaimerAccepted(context)
                    && FanPrefs.isEnabled(context)
                    && delaySec != FanPrefs.AUTOSTART_OFF) {
                Log.i(TAG, "Autostarting FanControlService after " + action + " (delay=" + delaySec + "s)");
                FanControlService.startWithDelay(context, delaySec);
            }
        }
    }
}
