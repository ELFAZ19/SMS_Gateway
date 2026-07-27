package com.elfaz19.smsgateway;

import android.app.Application;

import com.elfaz19.smsgateway.database.AppDatabase;
import com.elfaz19.smsgateway.services.SmsGatewayForegroundService;
import com.elfaz19.smsgateway.storage.PreferencesManager;
import com.elfaz19.smsgateway.utils.NotificationHelper;

public class SmsGatewayApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // 1. Create notification channel
        NotificationHelper.createNotificationChannel(this);

        // 2. Warm up Room Database
        AppDatabase.getInstance(this);

        // 3. Auto Start Gateway if configured
        PreferencesManager prefs = PreferencesManager.getInstance(this);
        if (prefs.isAutoStartEnabled() && prefs.isGatewayRunning()) {
            SmsGatewayForegroundService.startGateway(this);
        }
    }
}
