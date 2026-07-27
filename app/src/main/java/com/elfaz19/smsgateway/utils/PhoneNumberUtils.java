package com.elfaz19.smsgateway.utils;

public class PhoneNumberUtils {

    /**
     * Normalizes a phone number by stripping spaces, dashes, parentheses.
     */
    public static String normalizePhoneNumber(String rawNumber) {
        if (rawNumber == null) return "";
        String cleaned = rawNumber.replaceAll("[^0-9+]", "").trim();
        return cleaned;
    }

    /**
     * Checks if two phone numbers match (considering national vs international format prefixes).
     */
    public static boolean isSamePhoneNumber(String number1, String number2) {
        if (number1 == null || number2 == null) return false;

        String norm1 = normalizePhoneNumber(number1);
        String norm2 = normalizePhoneNumber(number2);

        if (norm1.equalsIgnoreCase(norm2)) return true;

        // If one has international prefix + and other doesn't, check suffix match (last 9 digits)
        String digits1 = norm1.replaceAll("[^0-9]", "");
        String digits2 = norm2.replaceAll("[^0-9]", "");

        if (digits1.length() >= 9 && digits2.length() >= 9) {
            String sub1 = digits1.substring(digits1.length() - 9);
            String sub2 = digits2.substring(digits2.length() - 9);
            return sub1.equals(sub2);
        }

        return digits1.equals(digits2);
    }

    public static boolean isValidPhoneNumber(String number) {
        if (number == null) return false;
        String normalized = normalizePhoneNumber(number);
        return normalized.length() >= 3 && normalized.length() <= 20;
    }
}
