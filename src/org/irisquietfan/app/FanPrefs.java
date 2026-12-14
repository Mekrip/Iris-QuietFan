package org.irisquietfan.app;

import android.content.Context;
import android.content.SharedPreferences;

public class FanPrefs {
    private static final String PREFS_NAME = "iris_quietfan_prefs";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_AUTOSTART = "autostart";
    private static final String KEY_LANGUAGE = "language";
    private static final String KEY_DISCLAIMER_VER = "disclaimer_accepted_ver";
    private static final String KEY_DISMISSED_MSG_ID = "dismissed_announcement_id";

    public static final int CURRENT_DISCLAIMER_VER = 1;

    public static final String LANG_AUTO = "auto";
    public static final String LANG_EN = "en";
    public static final String LANG_DE = "de";
    public static final String LANG_FR = "fr";
    public static final String LANG_ES = "es";
    public static final String LANG_TR = "tr";
    public static final String LANG_ZH = "zh";

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_ENABLED, false);
    }

    public static void setEnabled(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    public static boolean isAutostart(Context ctx) {
        return prefs(ctx).getBoolean(KEY_AUTOSTART, true);
    }

    public static void setAutostart(Context ctx, boolean autostart) {
        prefs(ctx).edit().putBoolean(KEY_AUTOSTART, autostart).apply();
    }

    public static String getLanguage(Context ctx) {
        return prefs(ctx).getString(KEY_LANGUAGE, LANG_AUTO);
    }

    public static void setLanguage(Context ctx, String lang) {
        prefs(ctx).edit().putString(KEY_LANGUAGE, lang).apply();
    }

    public static String nextLanguage(String current) {
        if (LANG_AUTO.equals(current)) return LANG_EN;
        if (LANG_EN.equals(current)) return LANG_DE;
        if (LANG_DE.equals(current)) return LANG_FR;
        if (LANG_FR.equals(current)) return LANG_ES;
        if (LANG_ES.equals(current)) return LANG_TR;
        if (LANG_TR.equals(current)) return LANG_ZH;
        return LANG_AUTO;
    }

    public static boolean isDisclaimerAccepted(Context ctx) {
        return prefs(ctx).getInt(KEY_DISCLAIMER_VER, 0) >= CURRENT_DISCLAIMER_VER;
    }

    public static void setDisclaimerAccepted(Context ctx) {
        prefs(ctx).edit().putInt(KEY_DISCLAIMER_VER, CURRENT_DISCLAIMER_VER).apply();
    }

    public static String getDismissedAnnouncementId(Context ctx) {
        return prefs(ctx).getString(KEY_DISMISSED_MSG_ID, "");
    }

    public static void setDismissedAnnouncementId(Context ctx, String id) {
        prefs(ctx).edit().putString(KEY_DISMISSED_MSG_ID, id != null ? id : "").apply();
    }
}
