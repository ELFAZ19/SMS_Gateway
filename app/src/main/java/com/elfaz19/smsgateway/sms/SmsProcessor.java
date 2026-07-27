package com.elfaz19.smsgateway.sms;

import android.content.Context;
import android.provider.Settings;

import com.elfaz19.smsgateway.constants.AppConstants;
import com.elfaz19.smsgateway.database.AppDatabase;
import com.elfaz19.smsgateway.database.entities.LogEntity;
import com.elfaz19.smsgateway.database.entities.StatsEntity;
import com.elfaz19.smsgateway.database.entities.WhitelistEntity;
import com.elfaz19.smsgateway.models.IncomingSmsRequest;
import com.elfaz19.smsgateway.models.IncomingSmsResponse;
import com.elfaz19.smsgateway.network.ApiClient;
import com.elfaz19.smsgateway.network.ApiService;
import com.elfaz19.smsgateway.network.NetworkUtils;
import com.elfaz19.smsgateway.storage.PreferencesManager;
import com.elfaz19.smsgateway.utils.AppExecutors;
import com.elfaz19.smsgateway.utils.DateTimeUtils;
import com.elfaz19.smsgateway.utils.PhoneNumberUtils;
import com.elfaz19.smsgateway.workers.PendingSmsRetryWorker;

import java.util.List;

import retrofit2.Response;

public class SmsProcessor {

    public static void processIncomingSms(final Context context, final String sender, final String body, final long timestamp, final int simSlot) {
        if (context == null || sender == null || body == null) {
            return;
        }

        AppExecutors.getInstance().diskIO().execute(() -> {
            AppDatabase db = AppDatabase.getInstance(context);

            // 1. Check if Gateway is running
            PreferencesManager prefs = PreferencesManager.getInstance(context);
            if (!prefs.isGatewayRunning()) {
                // Log gateway turned off notice
                db.logDao().insert(new LogEntity(
                        sender, body, AppConstants.DIRECTION_INCOMING,
                        AppConstants.STATUS_IGNORED, "GATEWAY_STOPPED",
                        timestamp, 0, "Gateway service is stopped"
                ));
                return;
            }

            // 2. Check Whitelist or Allow All Mode
            String normSender = PhoneNumberUtils.normalizePhoneNumber(sender);
            List<WhitelistEntity> whitelist = db.whitelistDao().getAllSync();

            WhitelistEntity matchedEntity = null;
            for (WhitelistEntity item : whitelist) {
                if (item.isEnabled() && PhoneNumberUtils.isSamePhoneNumber(item.getPhone(), normSender)) {
                    matchedEntity = item;
                    break;
                }
            }

            boolean allowAll = prefs.isAllowAllNumbers();
            if (matchedEntity == null && !allowAll) {
                // Not in whitelist or disabled
                db.logDao().insert(new LogEntity(
                        sender, body, AppConstants.DIRECTION_INCOMING,
                        AppConstants.STATUS_IGNORED, "NOT_IN_WHITELIST",
                        timestamp, 0, "Sender not in trusted whitelist"
                ));
                return;
            }

            // Update whitelist item last received time if matched
            if (matchedEntity != null) {
                matchedEntity.setLastReceivedAt(timestamp);
                db.whitelistDao().update(matchedEntity);
            }

            // 3. Update Statistics
            StatsEntity stats = db.statsDao().getStatsSync();
            if (stats == null) {
                stats = new StatsEntity();
            }
            stats.setTotalReceived(stats.getTotalReceived() + 1);
            stats.setLastIncomingTimestamp(timestamp);
            db.statsDao().insertOrUpdate(stats);

            // 4. Create Initial Log Entity
            LogEntity log = new LogEntity(
                    sender, body, AppConstants.DIRECTION_INCOMING,
                    AppConstants.STATUS_RECEIVED, "PROCESSING",
                    timestamp, 0, "Forwarding to server..."
            );
            long logId = db.logDao().insert(log);

            // 5. Send POST to /api/sms/incoming
            String deviceId = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
            String isoTime = DateTimeUtils.formatIso(timestamp);
            IncomingSmsRequest request = new IncomingSmsRequest(sender, body, isoTime, deviceId, simSlot);

            long startTime = System.currentTimeMillis();

            if (!NetworkUtils.isNetworkAvailable(context)) {
                // Queue for retry
                db.logDao().updateStatus(logId, AppConstants.STATUS_RECEIVED, "Offline. Enqueued for retry.");
                db.logDao().updateServerStatus(logId, "PENDING_RETRY");
                PendingSmsRetryWorker.enqueue(context);

                // Send offline fallback auto-reply if enabled
                if (prefs.isOfflineReplyEnabled()) {
                    String fallbackText = prefs.getOfflineFallbackReply();
                    LogEntity replyLog = new LogEntity(
                            sender, fallbackText, AppConstants.DIRECTION_OUTGOING,
                            AppConstants.STATUS_PENDING, "N/A",
                            System.currentTimeMillis(), 0, "Sending offline fallback reply..."
                    );
                    long replyLogId = db.logDao().insert(replyLog);
                    SmsSenderManager.sendSms(context, sender, fallbackText, replyLogId);
                }
                return;
            }

            try {
                ApiService apiService = ApiClient.getInstance(context).getApiService(context);
                Response<IncomingSmsResponse> response = apiService.postIncomingSms(request).execute();

                long elapsedMs = System.currentTimeMillis() - startTime;

                // Update Stats Response Time
                StatsEntity currentStats = db.statsDao().getStatsSync();
                if (currentStats != null) {
                    currentStats.setTotalResponseTimeMs(currentStats.getTotalResponseTimeMs() + elapsedMs);
                    currentStats.setResponseCount(currentStats.getResponseCount() + 1);
                    currentStats.setLastSyncTimestamp(System.currentTimeMillis());
                    currentStats.setTotalForwarded(currentStats.getTotalForwarded() + 1);
                    db.statsDao().insertOrUpdate(currentStats);
                }

                if (response.isSuccessful() && response.body() != null) {
                    IncomingSmsResponse resBody = response.body();
                    db.logDao().updateStatus(logId, AppConstants.STATUS_RECEIVED, "Server response received (" + elapsedMs + "ms)");
                    db.logDao().updateServerStatus(logId, "SENT_TO_SERVER");

                    String replyMessage = resBody.getReply();
                    if (replyMessage != null && !replyMessage.trim().isEmpty()) {
                        // Create Outgoing Log
                        LogEntity replyLog = new LogEntity(
                                sender, replyMessage, AppConstants.DIRECTION_OUTGOING,
                                AppConstants.STATUS_PENDING, "N/A",
                                System.currentTimeMillis(), 0, "Sending auto-reply..."
                        );
                        long replyLogId = db.logDao().insert(replyLog);

                        // Send Reply SMS via SmsManager
                        SmsSenderManager.sendSms(context, sender, replyMessage, replyLogId);
                    }
                } else {
                    String errorMsg = "Server error HTTP " + response.code();
                    db.logDao().updateStatus(logId, AppConstants.STATUS_RECEIVED, errorMsg);
                    db.logDao().updateServerStatus(logId, "SERVER_FAILED");

                    if (currentStats != null) {
                        currentStats.setFailedServerRequests(currentStats.getFailedServerRequests() + 1);
                        db.statsDao().insertOrUpdate(currentStats);
                    }
                }

            } catch (Exception e) {
                long elapsedMs = System.currentTimeMillis() - startTime;
                db.logDao().updateStatus(logId, AppConstants.STATUS_RECEIVED, "Network exception: " + e.getMessage());
                db.logDao().updateServerStatus(logId, "PENDING_RETRY");

                StatsEntity currentStats = db.statsDao().getStatsSync();
                if (currentStats != null) {
                    currentStats.setFailedServerRequests(currentStats.getFailedServerRequests() + 1);
                    db.statsDao().insertOrUpdate(currentStats);
                }

                PendingSmsRetryWorker.enqueue(context);
            }
        });
    }
}
