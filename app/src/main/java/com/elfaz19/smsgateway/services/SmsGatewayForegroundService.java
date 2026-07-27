package com.elfaz19.smsgateway.services;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.elfaz19.smsgateway.constants.AppConstants;
import com.elfaz19.smsgateway.database.AppDatabase;
import com.elfaz19.smsgateway.storage.PreferencesManager;
import com.elfaz19.smsgateway.utils.AppExecutors;
import com.elfaz19.smsgateway.utils.NotificationHelper;

public class SmsGatewayForegroundService extends Service {

    private PowerManager.WakeLock wakeLock;

    public static void startGateway(Context context) {
        Intent intent = new Intent(context, SmsGatewayForegroundService.class);
        intent.setAction(AppConstants.ACTION_START_GATEWAY);
        ContextCompat.startForegroundService(context, intent);
    }

    public static void stopGateway(Context context) {
        Intent intent = new Intent(context, SmsGatewayForegroundService.class);
        intent.setAction(AppConstants.ACTION_STOP_GATEWAY);
        context.startService(intent);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        acquireWakeLock();
    }

    @SuppressLint("WakelockTimeout")
    private void acquireWakeLock() {
        if (wakeLock == null) {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "SmsGateway::ServiceWakeLock");
                wakeLock.acquire();
            }
        }
    }

    private void releaseWakeLock() {
        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
            wakeLock = null;
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && AppConstants.ACTION_STOP_GATEWAY.equals(intent.getAction())) {
            stopSelfGateway();
            return START_NOT_STICKY;
        }

        PreferencesManager.getInstance(this).setGatewayRunning(true);

        AppExecutors.getInstance().diskIO().execute(() -> {
            int count = AppDatabase.getInstance(this).whitelistDao().getCountSync();
            Notification notification = NotificationHelper.buildForegroundNotification(this, count);

            AppExecutors.getInstance().mainThread().execute(() -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(AppConstants.NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
                } else {
                    startForeground(AppConstants.NOTIFICATION_ID, notification);
                }
            });
        });

        return START_STICKY;
    }

    private void stopSelfGateway() {
        PreferencesManager.getInstance(this).setGatewayRunning(false);
        releaseWakeLock();
        stopForeground(true);
        stopSelf();
    }

    @Override
    public void onDestroy() {
        releaseWakeLock();
        PreferencesManager.getInstance(this).setGatewayRunning(false);
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
