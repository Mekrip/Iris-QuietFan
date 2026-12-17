package org.irisquietfan.app;

import android.content.Context;
import android.content.SharedPreferences;

public class FanPrefs {
    private static final String PREFS_NAME = "iris_quietfan_prefs";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_AUTOSTART = "autostart"; // legacy boolean
    private static final String KEY_AUTOSTART_DELAY_SEC = "autostart_delay_sec";
    private static final String KEY_LANGUAGE = "language";
    private static final String KEY_DISCLAIMER_VER = "disclaimer_accepted_ver";
    private static final String KEY_DISMISSED_MSG_ID = "dismissed_announcement_id";

    // Sensitivity profiles & expert curve keys
    private static final String KEY_PROFILE = "sensitivity_profile";
    private static final String KEY_EXP_QUIET_F1 = "exp_quiet_f1";
    private static final String KEY_EXP_QUIET_F2 = "exp_quiet_f2";
    private static final String KEY_EXP_MID_ENABLED = "exp_mid_enabled";
    private static final String KEY_EXP_MID_TEMP = "exp_mid_temp";
    private static final String KEY_EXP_MID_F1 = "exp_mid_f1";
    private static final String KEY_EXP_MID_F2 = "exp_mid_f2";
    private static final String KEY_EXP_HIGH_ENABLED = "exp_high_enabled";
    private static final String KEY_EXP_HIGH_TEMP = "exp_high_temp";
    private static final String KEY_EXP_HIGH_F1 = "exp_high_f1";
    private static final String KEY_EXP_HIGH_F2 = "exp_high_f2";
    private static final String KEY_EXP_HANDOFF_TEMP = "exp_handoff_temp";

    public static final int CURRENT_DISCLAIMER_VER = 1;

    // Autostart delay modes (seconds; -1 = disabled)
    public static final int AUTOSTART_OFF = -1;
    public static final int AUTOSTART_IMMEDIATE = 0;
    public static final int AUTOSTART_15S = 15;
    public static final int AUTOSTART_30S = 30;
    public static final int AUTOSTART_60S = 60;

    // Sensitivity profiles (all preset profiles start quietly at 20% / 25%)
    public static final int PROFILE_COOL = 0;
    public static final int PROFILE_BALANCED = 1;
    public static final int PROFILE_EXTRA_QUIET = 2;
    public static final int PROFILE_EXPERT = 3;

    // Hard thermal & duty safety clamps for Expert mode
    public static final int MIN_FAN1 = 20;
    public static final int MIN_FAN2 = 25;
    public static final int MAX_FAN = 80;
    public static final int MIN_TEMP_C = 38;
    public static final int MAX_HANDOFF_TEMP_C = 52; // Always below JMGO's 52.5°C high-temp ramp & 57°C cutoff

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

    /**
     * Returns AUTOSTART_OFF (-1), AUTOSTART_IMMEDIATE (0), 15, 30, or 60 seconds.
     * Transparently migrates legacy boolean autostart preference.
     */
    public static int getAutostartDelaySec(Context ctx) {
        SharedPreferences p = prefs(ctx);
        if (p.contains(KEY_AUTOSTART_DELAY_SEC)) {
            int v = p.getInt(KEY_AUTOSTART_DELAY_SEC, AUTOSTART_IMMEDIATE);
            if (v == AUTOSTART_OFF || v == AUTOSTART_IMMEDIATE
                    || v == AUTOSTART_15S || v == AUTOSTART_30S || v == AUTOSTART_60S) {
                return v;
            }
            return AUTOSTART_IMMEDIATE;
        }
        boolean legacy = p.getBoolean(KEY_AUTOSTART, true);
        return legacy ? AUTOSTART_IMMEDIATE : AUTOSTART_OFF;
    }

    public static void setAutostartDelaySec(Context ctx, int delaySec) {
        prefs(ctx).edit()
                .putInt(KEY_AUTOSTART_DELAY_SEC, delaySec)
                .putBoolean(KEY_AUTOSTART, delaySec != AUTOSTART_OFF)
                .apply();
    }

    public static boolean isAutostartEnabled(Context ctx) {
        return getAutostartDelaySec(ctx) != AUTOSTART_OFF;
    }

    public static int getProfile(Context ctx) {
        int v = prefs(ctx).getInt(KEY_PROFILE, PROFILE_BALANCED);
        if (v < PROFILE_COOL || v > PROFILE_EXPERT) return PROFILE_BALANCED;
        return v;
    }

    public static void setProfile(Context ctx, int profile) {
        prefs(ctx).edit().putInt(KEY_PROFILE, profile).apply();
    }

    // --- Expert Mode Custom Curve Parameters ---

    public static int getExpQuietFan1(Context ctx) {
        return clamp(prefs(ctx).getInt(KEY_EXP_QUIET_F1, 20), MIN_FAN1, MAX_FAN);
    }

    public static int getExpQuietFan2(Context ctx) {
        return clamp(prefs(ctx).getInt(KEY_EXP_QUIET_F2, 25), MIN_FAN2, MAX_FAN);
    }

    public static boolean isExpMidEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_EXP_MID_ENABLED, true);
    }

    public static int getExpMidTemp(Context ctx) {
        return clamp(prefs(ctx).getInt(KEY_EXP_MID_TEMP, 45), MIN_TEMP_C, MAX_HANDOFF_TEMP_C - 2);
    }

    public static int getExpMidFan1(Context ctx) {
        return clamp(prefs(ctx).getInt(KEY_EXP_MID_F1, 25), MIN_FAN1, MAX_FAN);
    }

    public static int getExpMidFan2(Context ctx) {
        return clamp(prefs(ctx).getInt(KEY_EXP_MID_F2, 30), MIN_FAN2, MAX_FAN);
    }

    public static boolean isExpHighEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_EXP_HIGH_ENABLED, true);
    }

    public static int getExpHighTemp(Context ctx) {
        return clamp(prefs(ctx).getInt(KEY_EXP_HIGH_TEMP, 48), MIN_TEMP_C + 1, MAX_HANDOFF_TEMP_C - 1);
    }

    public static int getExpHighFan1(Context ctx) {
        return clamp(prefs(ctx).getInt(KEY_EXP_HIGH_F1, 30), MIN_FAN1, MAX_FAN);
    }

    public static int getExpHighFan2(Context ctx) {
        return clamp(prefs(ctx).getInt(KEY_EXP_HIGH_F2, 35), MIN_FAN2, MAX_FAN);
    }

    public static int getExpHandoffTemp(Context ctx) {
        return clamp(prefs(ctx).getInt(KEY_EXP_HANDOFF_TEMP, 51), 43, MAX_HANDOFF_TEMP_C);
    }

    public static void saveExpertCurve(Context ctx,
                                       int quietF1, int quietF2,
                                       boolean midEnabled, int midTemp, int midF1, int midF2,
                                       boolean highEnabled, int highTemp, int highF1, int highF2,
                                       int handoffTemp) {
        int q1 = clamp(quietF1, MIN_FAN1, MAX_FAN);
        int q2 = clamp(quietF2, MIN_FAN2, MAX_FAN);
        int ho = clamp(handoffTemp, 43, MAX_HANDOFF_TEMP_C);
        int ht = clamp(highTemp, MIN_TEMP_C + 1, ho - 1);
        int mt = clamp(midTemp, MIN_TEMP_C, highEnabled ? (ht - 1) : (ho - 1));
        int m1 = clamp(midF1, MIN_FAN1, MAX_FAN);
        int m2 = clamp(midF2, MIN_FAN2, MAX_FAN);
        int h1 = clamp(highF1, MIN_FAN1, MAX_FAN);
        int h2 = clamp(highF2, MIN_FAN2, MAX_FAN);

        prefs(ctx).edit()
                .putInt(KEY_EXP_QUIET_F1, q1)
                .putInt(KEY_EXP_QUIET_F2, q2)
                .putBoolean(KEY_EXP_MID_ENABLED, midEnabled)
                .putInt(KEY_EXP_MID_TEMP, mt)
                .putInt(KEY_EXP_MID_F1, m1)
                .putInt(KEY_EXP_MID_F2, m2)
                .putBoolean(KEY_EXP_HIGH_ENABLED, highEnabled)
                .putInt(KEY_EXP_HIGH_TEMP, ht)
                .putInt(KEY_EXP_HIGH_F1, h1)
                .putInt(KEY_EXP_HIGH_F2, h2)
                .putInt(KEY_EXP_HANDOFF_TEMP, ho)
                .apply();
    }

    public static void resetExpertCurve(Context ctx) {
        saveExpertCurve(ctx, 20, 25, true, 45, 25, 30, true, 48, 30, 35, 51);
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

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
