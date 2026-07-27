package com.elfaz19.smsgateway.receivers;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.telephony.SmsManager;

import com.elfaz19.smsgateway.constants.AppConstants;
import com.elfaz19.smsgateway.database.AppDatabase;
import com.elfaz19.smsgateway.database.entities.StatsEntity;
import com.elfaz19.smsgateway.models.StatusReportRequest;
import com.elfaz19.smsgateway.models.StatusReportResponse;
import com.elfaz19.smsgateway.network.ApiClient;
import com.elfaz19.smsgateway.network.ApiService;
import com.elfaz19.smsgateway.network.NetworkUtils;
import com.elfaz19.smsgateway.utils.AppExecutors;
import com.elfaz19.smsgateway.utils.DateTimeUtils;

import retrofit2.Response;

public class SmsSentReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;

        String sender = intent.getStringExtra(AppConstants.EXTRA_SMS_SENDER);
        long logId = intent.getLongExtra(AppConstants.EXTRA_LOG_ID, -1);

        String statusStr;
        int resultCode = getResultCode();

        switch (resultCode) {
            case Activity.RESULT_OK:
                statusStr = AppConstants.STATUS_SENT;
                break;
            case SmsManager.RESULT_ERROR_NO_SERVICE:
                statusStr = AppConstants.STATUS_NO_SERVICE;
                break;
            case SmsManager.RESULT_ERROR_RADIO_OFF:
                statusStr = AppConstants.STATUS_RADIO_OFF;
                break;
            case SmsManager.RESULT_ERROR_GENERIC_FAILURE:
                statusStr = AppConstants.STATUS_GENERIC_FAILURE;
                break;
            default:
                statusStr = AppConstants.STATUS_FAILED;
                break;
        }

        final String finalStatus = statusStr;

        AppExecutors.getInstance().diskIO().execute(() -> {
            AppDatabase db = AppDatabase.getInstance(context);

            // Update Log Entry
            if (logId > 0) {
                db.logDao().updateStatus(logId, finalStatus, "SMS send result: " + finalStatus);
            }

            // Update Stats
            StatsEntity stats = db.statsDao().getStatsSync();
            if (stats != null) {
                if (AppConstants.STATUS_SENT.equals(finalStatus)) {
                    stats.setRepliesSent(stats.getRepliesSent() + 1);
                } else {
                    stats.setFailedReplies(stats.getFailedReplies() + 1);
                }
                db.statsDao().insertOrUpdate(stats);
            }

            // Step 9: Report delivery status to the server (POST /api/sms/status)
            if (sender != null && NetworkUtils.isNetworkAvailable(context)) {
                try {
                    String timestamp = DateTimeUtils.getCurrentIsoTimestamp();
                    StatusReportRequest report = new StatusReportRequest(sender, finalStatus, timestamp);

                    ApiService apiService = ApiClient.getInstance(context).getApiService(context);
                    Response<StatusReportResponse> response = apiService.postSmsStatus(report).execute();
                    if (response.isSuccessful() && logId > 0) {
                        db.logDao().updateServerStatus(logId, "STATUS_REPORTED");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
}
