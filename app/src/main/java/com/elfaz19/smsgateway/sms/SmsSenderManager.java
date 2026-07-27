package com.elfaz19.smsgateway.sms;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.telephony.SmsManager;

import com.elfaz19.smsgateway.constants.AppConstants;
import com.elfaz19.smsgateway.receivers.SmsDeliveredReceiver;
import com.elfaz19.smsgateway.receivers.SmsSentReceiver;
import com.elfaz19.smsgateway.storage.PreferencesManager;

import java.util.ArrayList;

public class SmsSenderManager {

    public static void sendSms(Context context, String destinationAddress, String text, long logId) {
        if (context == null || destinationAddress == null || text == null || text.trim().isEmpty()) {
            return;
        }

        int delayMs = PreferencesManager.getInstance(context).getSmsSendDelayMs();
        if (delayMs > 0) {
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException ignored) {
            }
        }

        SmsManager smsManager;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            smsManager = context.getSystemService(SmsManager.class);
        } else {
            smsManager = SmsManager.getDefault();
        }

        if (smsManager == null) {
            return;
        }

        // Sent PendingIntent
        Intent sentIntent = new Intent(context, SmsSentReceiver.class);
        sentIntent.setAction(AppConstants.ACTION_SMS_SENT);
        sentIntent.putExtra(AppConstants.EXTRA_SMS_SENDER, destinationAddress);
        sentIntent.putExtra(AppConstants.EXTRA_LOG_ID, logId);
        PendingIntent sentPI = PendingIntent.getBroadcast(
                context,
                (int) (logId > 0 ? logId : System.currentTimeMillis()),
                sentIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Delivered PendingIntent
        Intent deliveredIntent = new Intent(context, SmsDeliveredReceiver.class);
        deliveredIntent.setAction(AppConstants.ACTION_SMS_DELIVERED);
        deliveredIntent.putExtra(AppConstants.EXTRA_SMS_SENDER, destinationAddress);
        deliveredIntent.putExtra(AppConstants.EXTRA_LOG_ID, logId);
        PendingIntent deliveredPI = PendingIntent.getBroadcast(
                context,
                (int) (logId > 0 ? logId : System.currentTimeMillis()),
                deliveredIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        ArrayList<String> parts = smsManager.divideMessage(text);
        if (parts.size() > 1) {
            ArrayList<PendingIntent> sentIntents = new ArrayList<>();
            ArrayList<PendingIntent> deliveredIntents = new ArrayList<>();
            for (int i = 0; i < parts.size(); i++) {
                sentIntents.add(sentPI);
                deliveredIntents.add(deliveredPI);
            }
            smsManager.sendMultipartTextMessage(destinationAddress, null, parts, sentIntents, deliveredIntents);
        } else {
            smsManager.sendTextMessage(destinationAddress, null, text, sentPI, deliveredPI);
        }
    }
}
