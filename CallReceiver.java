package com.appsilencer.app.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.telephony.TelephonyManager;

import com.appsilencer.app.service.CallMonitorService;
import com.appsilencer.app.utils.PreferencesManager;

/**
 * Backup receiver for call state. Primary handling is in the foreground service.
 * This receiver can restart the service if needed.
 */
public class CallReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (TelephonyManager.ACTION_PHONE_STATE_CHANGED.equals(intent.getAction())) {
            PreferencesManager prefs = PreferencesManager.getInstance(context);
            if (prefs.isServiceEnabled()) {
                // Ensure service is running when a call comes in
                CallMonitorService.startService(context);
            }
        }
    }
}
