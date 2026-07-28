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

    private String getStringSafe(String key, String defValue) {
        try {
            String val = sharedPreferences.getString(key, defValue);
            return val != null ? val : defValue;
        } catch (Exception e) {
            return defValue;
        }
    }

    private boolean getBooleanSafe(String key, boolean defValue) {
        try {
            return sharedPreferences.getBoolean(key, defValue);
        } catch (Exception e) {
            return defValue;
        }
    }

    private int getIntSafe(String key, int defValue) {
        try {
            return sharedPreferences.getInt(key, defValue);
        } catch (Exception e) {
            return defValue;
        }
    }

    // Base Server URL
    public String getServerUrl() {
        return getStringSafe(AppConstants.PREF_KEY_SERVER_URL, AppConstants.DEFAULT_BASE_URL);
    }

    public void setServerUrl(String url) {
        try { sharedPreferences.edit().putString(AppConstants.PREF_KEY_SERVER_URL, url).apply(); } catch (Exception ignored) {}
    }

    // API Token
    public String getApiToken() {
        return getStringSafe(AppConstants.PREF_KEY_API_TOKEN, "");
    }

    public void setApiToken(String token) {
        try { sharedPreferences.edit().putString(AppConstants.PREF_KEY_API_TOKEN, token).apply(); } catch (Exception ignored) {}
    }

    // Timeout (seconds)
    public int getTimeoutSec() {
        return getIntSafe(AppConstants.PREF_KEY_TIMEOUT_SEC, AppConstants.DEFAULT_TIMEOUT_SECONDS);
    }

    public void setTimeoutSec(int timeoutSec) {
        try { sharedPreferences.edit().putInt(AppConstants.PREF_KEY_TIMEOUT_SEC, timeoutSec).apply(); } catch (Exception ignored) {}
    }

    // Retry Count
    public int getRetryCount() {
        return getIntSafe(AppConstants.PREF_KEY_RETRY_COUNT, AppConstants.DEFAULT_RETRY_COUNT);
    }

    public void setRetryCount(int count) {
        try { sharedPreferences.edit().putInt(AppConstants.PREF_KEY_RETRY_COUNT, count).apply(); } catch (Exception ignored) {}
    }

    // Auto Start Gateway
    public boolean isAutoStartEnabled() {
        return getBooleanSafe(AppConstants.PREF_KEY_AUTO_START, true);
    }

    public void setAutoStartEnabled(boolean enabled) {
        try { sharedPreferences.edit().putBoolean(AppConstants.PREF_KEY_AUTO_START, enabled).apply(); } catch (Exception ignored) {}
    }

    // Start after Reboot
    public boolean isBootStartEnabled() {
        return getBooleanSafe(AppConstants.PREF_KEY_BOOT_START, true);
    }

    public void setBootStartEnabled(boolean enabled) {
        try { sharedPreferences.edit().putBoolean(AppConstants.PREF_KEY_BOOT_START, enabled).apply(); } catch (Exception ignored) {}
    }

    // SMS Send Delay (ms)
    public int getSmsSendDelayMs() {
        return getIntSafe(AppConstants.PREF_KEY_SMS_DELAY_MS, AppConstants.DEFAULT_SMS_DELAY_MS);
    }

    public void setSmsSendDelayMs(int delayMs) {
        try { sharedPreferences.edit().putInt(AppConstants.PREF_KEY_SMS_DELAY_MS, delayMs).apply(); } catch (Exception ignored) {}
    }

    // Logging Level
    public String getLogLevel() {
        return getStringSafe(AppConstants.PREF_KEY_LOG_LEVEL, AppConstants.DEFAULT_LOG_LEVEL);
    }

    public void setLogLevel(String level) {
        try { sharedPreferences.edit().putString(AppConstants.PREF_KEY_LOG_LEVEL, level).apply(); } catch (Exception ignored) {}
    }

    // Gateway Active State
    public boolean isGatewayRunning() {
        return getBooleanSafe(AppConstants.PREF_KEY_GATEWAY_RUNNING, false);
    }

    public void setGatewayRunning(boolean running) {
        try { sharedPreferences.edit().putBoolean(AppConstants.PREF_KEY_GATEWAY_RUNNING, running).apply(); } catch (Exception ignored) {}
    }

    // Notification Options
    public boolean isNotificationEnabled() {
        return getBooleanSafe(AppConstants.PREF_KEY_NOTIF_ENABLED, true);
    }

    public void setNotificationEnabled(boolean enabled) {
        try { sharedPreferences.edit().putBoolean(AppConstants.PREF_KEY_NOTIF_ENABLED, enabled).apply(); } catch (Exception ignored) {}
    }

    // Allow All Sender Numbers (Wildcard Mode)
    public boolean isAllowAllNumbers() {
        return getBooleanSafe("pref_allow_all_numbers", false);
    }

    public void setAllowAllNumbers(boolean allowAll) {
        try { sharedPreferences.edit().putBoolean("pref_allow_all_numbers", allowAll).apply(); } catch (Exception ignored) {}
    }

    // Offline Fallback Auto-Reply
    public boolean isOfflineReplyEnabled() {
        return getBooleanSafe("pref_offline_reply_enabled", false);
    }

    public void setOfflineReplyEnabled(boolean enabled) {
        try { sharedPreferences.edit().putBoolean("pref_offline_reply_enabled", enabled).apply(); } catch (Exception ignored) {}
    }

    public String getOfflineFallbackReply() {
        return getStringSafe("pref_offline_fallback_reply", "Service temporarily offline. We received your message.");
    }

    public void setOfflineFallbackReply(String reply) {
        try { sharedPreferences.edit().putString("pref_offline_fallback_reply", reply).apply(); } catch (Exception ignored) {}
    }

    // Reset All Preferences
    public void resetAll() {
        try { sharedPreferences.edit().clear().apply(); } catch (Exception ignored) {}
    }
}
