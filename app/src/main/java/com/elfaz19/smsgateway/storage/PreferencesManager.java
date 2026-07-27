package com.elfaz19.smsgateway.storage;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.elfaz19.smsgateway.constants.AppConstants;

public class PreferencesManager {

    private static final String PREF_FILE_NAME = "sms_gateway_encrypted_prefs";
    private static PreferencesManager sInstance;
    private SharedPreferences sharedPreferences;

    private PreferencesManager(Context context) {
        try {
            MasterKey masterKey = new MasterKey.Builder(context.getApplicationContext())
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            sharedPreferences = EncryptedSharedPreferences.create(
                    context.getApplicationContext(),
                    PREF_FILE_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (Exception e) {
            // Fallback to standard SharedPreferences if Keystore error occurs
            sharedPreferences = context.getApplicationContext().getSharedPreferences("sms_gateway_prefs_fallback", Context.MODE_PRIVATE);
        }
    }

    public static synchronized PreferencesManager getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new PreferencesManager(context);
        }
        return sInstance;
    }

    // Base Server URL
    public String getServerUrl() {
        return sharedPreferences.getString(AppConstants.PREF_KEY_SERVER_URL, AppConstants.DEFAULT_BASE_URL);
    }

    public void setServerUrl(String url) {
        sharedPreferences.edit().putString(AppConstants.PREF_KEY_SERVER_URL, url).apply();
    }

    // API Token
    public String getApiToken() {
        return sharedPreferences.getString(AppConstants.PREF_KEY_API_TOKEN, "");
    }

    public void setApiToken(String token) {
        sharedPreferences.edit().putString(AppConstants.PREF_KEY_API_TOKEN, token).apply();
    }

    // Timeout (seconds)
    public int getTimeoutSec() {
        return sharedPreferences.getInt(AppConstants.PREF_KEY_TIMEOUT_SEC, AppConstants.DEFAULT_TIMEOUT_SECONDS);
    }

    public void setTimeoutSec(int timeoutSec) {
        sharedPreferences.edit().putInt(AppConstants.PREF_KEY_TIMEOUT_SEC, timeoutSec).apply();
    }

    // Retry Count
    public int getRetryCount() {
        return sharedPreferences.getInt(AppConstants.PREF_KEY_RETRY_COUNT, AppConstants.DEFAULT_RETRY_COUNT);
    }

    public void setRetryCount(int count) {
        sharedPreferences.edit().putInt(AppConstants.PREF_KEY_RETRY_COUNT, count).apply();
    }

    // Auto Start Gateway
    public boolean isAutoStartEnabled() {
        return sharedPreferences.getBoolean(AppConstants.PREF_KEY_AUTO_START, true);
    }

    public void setAutoStartEnabled(boolean enabled) {
        sharedPreferences.edit().putBoolean(AppConstants.PREF_KEY_AUTO_START, enabled).apply();
    }

    // Start after Reboot
    public boolean isBootStartEnabled() {
        return sharedPreferences.getBoolean(AppConstants.PREF_KEY_BOOT_START, true);
    }

    public void setBootStartEnabled(boolean enabled) {
        sharedPreferences.edit().putBoolean(AppConstants.PREF_KEY_BOOT_START, enabled).apply();
    }

    // SMS Send Delay (ms)
    public int getSmsSendDelayMs() {
        return sharedPreferences.getInt(AppConstants.PREF_KEY_SMS_DELAY_MS, AppConstants.DEFAULT_SMS_DELAY_MS);
    }

    public void setSmsSendDelayMs(int delayMs) {
        sharedPreferences.edit().putInt(AppConstants.PREF_KEY_SMS_DELAY_MS, delayMs).apply();
    }

    // Logging Level
    public String getLogLevel() {
        return sharedPreferences.getString(AppConstants.PREF_KEY_LOG_LEVEL, AppConstants.DEFAULT_LOG_LEVEL);
    }

    public void setLogLevel(String level) {
        sharedPreferences.edit().putString(AppConstants.PREF_KEY_LOG_LEVEL, level).apply();
    }

    // Gateway Active State
    public boolean isGatewayRunning() {
        return sharedPreferences.getBoolean(AppConstants.PREF_KEY_GATEWAY_RUNNING, false);
    }

    public void setGatewayRunning(boolean running) {
        sharedPreferences.edit().putBoolean(AppConstants.PREF_KEY_GATEWAY_RUNNING, running).apply();
    }

    // Notification Options
    public boolean isNotificationEnabled() {
        return sharedPreferences.getBoolean(AppConstants.PREF_KEY_NOTIF_ENABLED, true);
    }

    public void setNotificationEnabled(boolean enabled) {
        sharedPreferences.edit().putBoolean(AppConstants.PREF_KEY_NOTIF_ENABLED, enabled).apply();
    }

    // Allow All Sender Numbers (Wildcard Mode)
    public boolean isAllowAllNumbers() {
        return sharedPreferences.getBoolean("pref_allow_all_numbers", false);
    }

    public void setAllowAllNumbers(boolean allowAll) {
        sharedPreferences.edit().putBoolean("pref_allow_all_numbers", allowAll).apply();
    }

    // Offline Fallback Auto-Reply
    public boolean isOfflineReplyEnabled() {
        return sharedPreferences.getBoolean("pref_offline_reply_enabled", false);
    }

    public void setOfflineReplyEnabled(boolean enabled) {
        sharedPreferences.edit().putBoolean("pref_offline_reply_enabled", enabled).apply();
    }

    public String getOfflineFallbackReply() {
        return sharedPreferences.getString("pref_offline_fallback_reply", "Service temporarily offline. We received your message.");
    }

    public void setOfflineFallbackReply(String reply) {
        sharedPreferences.edit().putString("pref_offline_fallback_reply", reply).apply();
    }

    // Reset All Preferences
    public void resetAll() {
        sharedPreferences.edit().clear().apply();
    }
}
