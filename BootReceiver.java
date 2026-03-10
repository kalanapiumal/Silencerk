package com.appsilencer.app.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.appsilencer.app.service.CallMonitorService;
import com.appsilencer.app.utils.PreferencesManager;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action) ||
                Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            PreferencesManager prefs = PreferencesManager.getInstance(context);
            if (prefs.isServiceEnabled()) {
                CallMonitorService.startService(context);
            }
        }
    }
}
