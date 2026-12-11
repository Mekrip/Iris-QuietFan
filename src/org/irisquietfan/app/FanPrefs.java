package org.irisquietfan.app;

import android.content.Context;
import android.content.SharedPreferences;

public class FanPrefs {
    private static final String PREFS_NAME = "iris_quietfan_prefs";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_AUTOSTART = "autostart";
    private static final String KEY_PROFILE = "profile";
    private static final String KEY_LANGUAGE = "language";

    public static final int PROFILE_QUIET = 0;     // 20% / 25%
    public static final int PROFILE_BALANCED = 1;  // 24% / 29%

    public static final String LANG_AUTO = "auto";
    public static final String LANG_EN = "en";
    public static final String LANG_DE = "de";
    public static final String LANG_FR = "fr";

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

    public static int getProfile(Context ctx) {
        return prefs(ctx).getInt(KEY_PROFILE, PROFILE_QUIET);
    }

    public static void setProfile(Context ctx, int profile) {
        prefs(ctx).edit().putInt(KEY_PROFILE, profile).apply();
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
        return LANG_AUTO;
    }
}
