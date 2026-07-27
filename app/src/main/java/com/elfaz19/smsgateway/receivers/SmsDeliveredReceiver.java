package com.elfaz19.smsgateway.receivers;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.elfaz19.smsgateway.constants.AppConstants;
import com.elfaz19.smsgateway.database.AppDatabase;
import com.elfaz19.smsgateway.utils.AppExecutors;

public class SmsDeliveredReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        long logId = intent.getLongExtra(AppConstants.EXTRA_LOG_ID, -1);

        int resultCode = getResultCode();
        String resultText = (resultCode == Activity.RESULT_OK) ? "Delivered to device" : "Delivery failed";

        if (logId > 0) {
            AppExecutors.getInstance().diskIO().execute(() -> {
                AppDatabase db = AppDatabase.getInstance(context);
                db.logDao().updateStatus(logId, AppConstants.STATUS_SENT, resultText);
            });
        }
    }
}
