package com.elfaz19.smsgateway.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.elfaz19.smsgateway.services.SmsGatewayForegroundService;
import com.elfaz19.smsgateway.storage.PreferencesManager;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();

        if (Intent.ACTION_BOOT_COMPLETED.equals(action) || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            PreferencesManager prefs = PreferencesManager.getInstance(context);
            if (prefs.isBootStartEnabled() && prefs.isAutoStartEnabled()) {
                SmsGatewayForegroundService.startGateway(context);
            }
        }
    }
}
