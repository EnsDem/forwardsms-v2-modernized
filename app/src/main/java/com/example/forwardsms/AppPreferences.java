package com.example.forwardsms;

import android.content.Context;
import android.content.SharedPreferences;

public final class AppPreferences {

    private static final String PREFS_NAME = "forwardsms_prefs";
    private static final String KEY_FORWARDING_ENABLED = "forwarding_enabled";
    private static final String KEY_NOTIFICATIONS_ENABLED = "notifications_enabled";
    private static final String KEY_SMS_PERMISSION_REQUESTED = "sms_permission_requested";

    private AppPreferences() {
    }

    private static SharedPreferences getPrefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isForwardingEnabled(Context context) {
        return getPrefs(context).getBoolean(KEY_FORWARDING_ENABLED, true);
    }

    public static void setForwardingEnabled(Context context, boolean enabled) {
        getPrefs(context).edit().putBoolean(KEY_FORWARDING_ENABLED, enabled).apply();
    }

    public static boolean areNotificationsEnabled(Context context) {
        return getPrefs(context).getBoolean(KEY_NOTIFICATIONS_ENABLED, true);
    }

    public static void setNotificationsEnabled(Context context, boolean enabled) {
        getPrefs(context).edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply();
    }

    public static boolean hasRequestedSmsPermissions(Context context) {
        return getPrefs(context).getBoolean(KEY_SMS_PERMISSION_REQUESTED, false);
    }

    public static void setRequestedSmsPermissions(Context context, boolean requested) {
        getPrefs(context).edit().putBoolean(KEY_SMS_PERMISSION_REQUESTED, requested).apply();
    }
}
