package com.elfaz19.smsgateway.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DateTimeUtils {

    private static final String ISO_FORMAT = "yyyy-MM-dd'T'HH:mm:ss'Z'";
    private static final String DISPLAY_FORMAT = "yyyy-MM-dd HH:mm:ss";
    private static final String TIME_ONLY_FORMAT = "HH:mm:ss";

    public static String formatIso(long timestamp) {
        if (timestamp <= 0) return "";
        SimpleDateFormat sdf = new SimpleDateFormat(ISO_FORMAT, Locale.US);
        return sdf.format(new Date(timestamp));
    }

    public static String formatDisplay(long timestamp) {
        if (timestamp <= 0) return "N/A";
        SimpleDateFormat sdf = new SimpleDateFormat(DISPLAY_FORMAT, Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }

    public static String formatTimeOnly(long timestamp) {
        if (timestamp <= 0) return "--:--";
        SimpleDateFormat sdf = new SimpleDateFormat(TIME_ONLY_FORMAT, Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }

    public static String getCurrentIsoTimestamp() {
        return formatIso(System.currentTimeMillis());
    }
}
