package com.elfaz19.smsgateway.constants;

public final class AppConstants {

    private AppConstants() {
        // Private constructor to prevent instantiation
    }

    // Default Configuration
    public static final String DEFAULT_BASE_URL = "https://api.example.com/";
    public static final int DEFAULT_TIMEOUT_SECONDS = 15;
    public static final int DEFAULT_RETRY_COUNT = 3;
    public static final int DEFAULT_SMS_DELAY_MS = 1000;
    public static final String DEFAULT_LOG_LEVEL = "INFO";

    // Intent Actions & Extras
    public static final String ACTION_START_GATEWAY = "com.elfaz19.smsgateway.ACTION_START_GATEWAY";
    public static final String ACTION_STOP_GATEWAY = "com.elfaz19.smsgateway.ACTION_STOP_GATEWAY";
    public static final String ACTION_SMS_SENT = "com.elfaz19.smsgateway.ACTION_SMS_SENT";
    public static final String ACTION_SMS_DELIVERED = "com.elfaz19.smsgateway.ACTION_SMS_DELIVERED";

    public static final String EXTRA_SMS_SENDER = "extra_sms_sender";
    public static final String EXTRA_SMS_BODY = "extra_sms_body";
    public static final String EXTRA_SMS_TIMESTAMP = "extra_sms_timestamp";
    public static final String EXTRA_SMS_SLOT = "extra_sms_slot";
    public static final String EXTRA_LOG_ID = "extra_log_id";

    // Notification Channel
    public static final String NOTIFICATION_CHANNEL_ID = "sms_gateway_service_channel";
    public static final String NOTIFICATION_CHANNEL_NAME = "SMS Gateway Service";
    public static final int NOTIFICATION_ID = 1001;

    // Database
    public static final String DATABASE_NAME = "sms_gateway_db";

    // Preferences Keys
    public static final String PREF_KEY_SERVER_URL = "pref_server_url";
    public static final String PREF_KEY_API_TOKEN = "pref_api_token";
    public static final String PREF_KEY_TIMEOUT_SEC = "pref_timeout_sec";
    public static final String PREF_KEY_RETRY_COUNT = "pref_retry_count";
    public static final String PREF_KEY_AUTO_START = "pref_auto_start";
    public static final String PREF_KEY_BOOT_START = "pref_boot_start";
    public static final String PREF_KEY_SMS_DELAY_MS = "pref_sms_delay_ms";
    public static final String PREF_KEY_LOG_LEVEL = "pref_log_level";
    public static final String PREF_KEY_GATEWAY_RUNNING = "pref_gateway_running";
    public static final String PREF_KEY_NOTIF_ENABLED = "pref_notif_enabled";

    // Status Constants
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_SENT = "SENT";
    public static final String STATUS_FAILED = "FAILED";
    public static final String STATUS_NO_SERVICE = "NO_SERVICE";
    public static final String STATUS_RADIO_OFF = "RADIO_OFF";
    public static final String STATUS_GENERIC_FAILURE = "GENERIC_FAILURE";
    public static final String STATUS_RECEIVED = "RECEIVED";
    public static final String STATUS_IGNORED = "IGNORED";

    // Log Directions
    public static final String DIRECTION_INCOMING = "INCOMING";
    public static final String DIRECTION_OUTGOING = "OUTGOING";
    public static final String DIRECTION_SYSTEM = "SYSTEM";
}
