package org.irisquietfan.app;

import android.content.Context;

/**
 * Immutable thermal fan curve resolved from the active sensitivity profile or Expert settings.
 * Supports up to 3 controlled tiers (0=Quiet, 1=Middle [optional], 2=Standard/High [optional])
 * plus mandatory tier 3 (Safety handoff to JMGO Stock Auto/PID).
 */
public class FanCurve {
    public static final int TIER_QUIET = 0;
    public static final int TIER_MID = 1;
    public static final int TIER_HIGH = 2;
    public static final int TIER_HANDOFF = 3;

    public static final double HYSTERESIS_STEP = 1.5;
    public static final double HYSTERESIS_HANDOFF = 2.5;

    public final int profile;

    public final int quietFan1;
    public final int quietFan2;

    public final boolean midEnabled;
    public final double midTemp;
    public final int midFan1;
    public final int midFan2;

    public final boolean highEnabled;
    public final double highTemp;
    public final int highFan1;
    public final int highFan2;

    public final double handoffTemp;
    public final double dmdStepTemp;
    public final double dmdHandoffTemp;

    public FanCurve(int profile,
                    int quietFan1, int quietFan2,
                    boolean midEnabled, double midTemp, int midFan1, int midFan2,
                    boolean highEnabled, double highTemp, int highFan1, int highFan2,
                    double handoffTemp, double dmdStepTemp, double dmdHandoffTemp) {
        this.profile = profile;
        this.quietFan1 = Math.max(FanPrefs.MIN_FAN1, Math.min(100, quietFan1));
        this.quietFan2 = Math.max(FanPrefs.MIN_FAN2, Math.min(100, quietFan2));

        // Enforce strict safety ceiling below JMGO's 52.5°C high-temp ramp
        this.handoffTemp = Math.max(43.0, Math.min((double) FanPrefs.MAX_HANDOFF_TEMP_C, handoffTemp));
        this.dmdHandoffTemp = Math.max(55.0, Math.min(62.0, dmdHandoffTemp));
        this.dmdStepTemp = Math.min(dmdStepTemp, this.dmdHandoffTemp - 3.0);

        boolean hEn = highEnabled && highTemp < this.handoffTemp;
        double hT = hEn ? Math.max(FanPrefs.MIN_TEMP_C + 1, Math.min(this.handoffTemp - 1.0, highTemp)) : this.handoffTemp;

        boolean mEn = midEnabled && midTemp < (hEn ? hT : this.handoffTemp);
        double mT = mEn ? Math.max(FanPrefs.MIN_TEMP_C, Math.min((hEn ? hT : this.handoffTemp) - 1.0, midTemp)) : hT;

        this.midEnabled = mEn;
        this.midTemp = mT;
        this.midFan1 = Math.max(FanPrefs.MIN_FAN1, Math.min(100, midFan1));
        this.midFan2 = Math.max(FanPrefs.MIN_FAN2, Math.min(100, midFan2));

        this.highEnabled = hEn;
        this.highTemp = hT;
        this.highFan1 = Math.max(FanPrefs.MIN_FAN1, Math.min(100, highFan1));
        this.highFan2 = Math.max(FanPrefs.MIN_FAN2, Math.min(100, highFan2));
    }

    public static FanCurve forContext(Context ctx) {
        return forProfile(ctx, FanPrefs.getProfile(ctx));
    }

    public static FanCurve forProfile(Context ctx, int profile) {
        if (profile == FanPrefs.PROFILE_COOL) {
            return new FanCurve(
                    FanPrefs.PROFILE_COOL,
                    20, 25,
                    false, 43.0, 25, 30,
                    true, 43.0, 30, 35,
                    46.0, 54.0, 58.0);
        }
        if (profile == FanPrefs.PROFILE_EXTRA_QUIET) {
            return new FanCurve(
                    FanPrefs.PROFILE_EXTRA_QUIET,
                    20, 25,
                    true, 47.0, 25, 30,
                    false, 51.0, 30, 35,
                    51.0, 56.0, 60.0);
        }
        if (profile == FanPrefs.PROFILE_EXPERT) {
            return new FanCurve(
                    FanPrefs.PROFILE_EXPERT,
                    FanPrefs.getExpQuietFan1(ctx), FanPrefs.getExpQuietFan2(ctx),
                    FanPrefs.isExpMidEnabled(ctx), FanPrefs.getExpMidTemp(ctx),
                    FanPrefs.getExpMidFan1(ctx), FanPrefs.getExpMidFan2(ctx),
                    FanPrefs.isExpHighEnabled(ctx), FanPrefs.getExpHighTemp(ctx),
                    FanPrefs.getExpHighFan1(ctx), FanPrefs.getExpHighFan2(ctx),
                    FanPrefs.getExpHandoffTemp(ctx), 55.0, 60.0);
        }
        // Default: PROFILE_BALANCED
        return new FanCurve(
                FanPrefs.PROFILE_BALANCED,
                20, 25,
                false, 45.0, 25, 30,
                true, 45.0, 30, 35,
                49.0, 55.0, 60.0);
    }

    public int[] dutyForTier(int tier) {
        if (tier == TIER_QUIET) return new int[]{quietFan1, quietFan2};
        if (tier == TIER_MID && midEnabled) return new int[]{midFan1, midFan2};
        if (tier == TIER_HIGH && highEnabled) return new int[]{highFan1, highFan2};
        if (highEnabled) return new int[]{highFan1, highFan2};
        if (midEnabled) return new int[]{midFan1, midFan2};
        return new int[]{quietFan1, quietFan2};
    }

    /**
     * Computes next tier (0=Quiet, 1=Mid, 2=High, 3=Handoff) with clean hysteresis.
     */
    public int computeNextTier(int curTier, double maxLaser, double dmd) {
        int raw = rawTier(maxLaser, dmd);
        if (raw >= curTier) {
            return raw; // Step UP immediately
        }

        // Step DOWN only after cooling past hysteresis margin
        if (curTier == TIER_HANDOFF) {
            if (maxLaser > handoffTemp - HYSTERESIS_HANDOFF || dmd > dmdHandoffTemp - 4.0) {
                return TIER_HANDOFF;
            }
            return highestControlledTier();
        }
        if (curTier == TIER_HIGH) {
            if (!highEnabled) return raw;
            if (maxLaser > highTemp - HYSTERESIS_STEP || dmd > dmdStepTemp - 2.0) {
                return TIER_HIGH;
            }
            return midEnabled ? Math.max(raw, TIER_MID) : TIER_QUIET;
        }
        if (curTier == TIER_MID) {
            if (!midEnabled) return TIER_QUIET;
            if (maxLaser > midTemp - HYSTERESIS_STEP || dmd > dmdStepTemp - 2.0) {
                return TIER_MID;
            }
            return TIER_QUIET;
        }
        return TIER_QUIET;
    }

    private int rawTier(double maxLaser, double dmd) {
        if (maxLaser >= handoffTemp || dmd >= dmdHandoffTemp) {
            return TIER_HANDOFF;
        }
        if (highEnabled && (maxLaser >= highTemp || dmd >= dmdStepTemp)) {
            return TIER_HIGH;
        }
        if (midEnabled && (maxLaser >= midTemp || (!highEnabled && dmd >= dmdStepTemp))) {
            return TIER_MID;
        }
        return TIER_QUIET;
    }

    private int highestControlledTier() {
        if (highEnabled) return TIER_HIGH;
        if (midEnabled) return TIER_MID;
        return TIER_QUIET;
    }

    /**
     * Concise one-line curve preview, e.g.:
     * "< 45°C → 20/25%  |  45–49°C → 30/35%  |  ≥ 49°C → Auto"
     */
    public String formatShortSummary(String autoLabel) {
        StringBuilder sb = new StringBuilder();
        double firstUp = midEnabled ? midTemp : (highEnabled ? highTemp : handoffTemp);
        sb.append("< ").append(fmtTemp(firstUp)).append(" °C → ")
          .append(quietFan1).append("/").append(quietFan2).append("%");

        if (midEnabled) {
            double midEnd = highEnabled ? highTemp : handoffTemp;
            sb.append("   |   ").append(fmtTemp(midTemp)).append("–").append(fmtTemp(midEnd))
              .append(" °C → ").append(midFan1).append("/").append(midFan2).append("%");
        }
        if (highEnabled) {
            sb.append("   |   ").append(fmtTemp(highTemp)).append("–").append(fmtTemp(handoffTemp))
              .append(" °C → ").append(highFan1).append("/").append(highFan2).append("%");
        }
        sb.append("   |   ≥ ").append(fmtTemp(handoffTemp)).append(" °C → ").append(autoLabel);
        return sb.toString();
    }

    private static String fmtTemp(double t) {
        if (Math.abs(t - Math.rint(t)) < 0.05) {
            return String.valueOf((int) Math.rint(t));
        }
        return String.format(java.util.Locale.US, "%.1f", t);
    }
}
