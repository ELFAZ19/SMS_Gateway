package com.elfaz19.smsgateway.workers;

import android.content.Context;
import android.provider.Settings;

import androidx.annotation.NonNull;
import androidx.work.Constraints;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.elfaz19.smsgateway.database.AppDatabase;
import com.elfaz19.smsgateway.database.entities.LogEntity;
import com.elfaz19.smsgateway.models.IncomingSmsRequest;
import com.elfaz19.smsgateway.models.IncomingSmsResponse;
import com.elfaz19.smsgateway.network.ApiClient;
import com.elfaz19.smsgateway.network.ApiService;
import com.elfaz19.smsgateway.utils.DateTimeUtils;

import java.util.List;

import retrofit2.Response;

public class PendingSmsRetryWorker extends Worker {

    private static final String WORK_NAME = "PendingSmsRetryWorker";

    public PendingSmsRetryWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    public static void enqueue(Context context) {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(PendingSmsRetryWorker.class)
                .setConstraints(constraints)
                .build();

        WorkManager.getInstance(context.getApplicationContext())
                .enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.KEEP, request);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        AppDatabase db = AppDatabase.getInstance(context);

        List<LogEntity> pendingLogs = db.logDao().getPendingRetrySync();
        if (pendingLogs == null || pendingLogs.isEmpty()) {
            return Result.success();
        }

        String deviceId = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
        ApiService apiService = ApiClient.getInstance(context).getApiService(context);

        for (LogEntity log : pendingLogs) {
            String isoTime = DateTimeUtils.formatIso(log.getTimestamp());
            IncomingSmsRequest request = new IncomingSmsRequest(log.getSender(), log.getMessage(), isoTime, deviceId, 0);

            try {
                Response<IncomingSmsResponse> response = apiService.postIncomingSms(request).execute();
                if (response.isSuccessful() && response.body() != null) {
                    db.logDao().updateServerStatus(log.getId(), "SENT_TO_SERVER");
                    db.logDao().updateStatus(log.getId(), log.getStatus(), "Retried & sent to server");
                }
            } catch (Exception ignored) {
            }
        }

        return Result.success();
    }
}
