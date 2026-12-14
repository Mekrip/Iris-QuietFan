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
            if (FanPrefs.isDisclaimerAccepted(context)
                    && FanPrefs.isEnabled(context)
                    && FanPrefs.isAutostart(context)) {
                Log.i(TAG, "Autostarting FanControlService after " + action);
                FanControlService.start(context);
            }
        }
    }
}
