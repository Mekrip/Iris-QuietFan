package org.irisquietfan.app;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.util.Locale;

public class MainActivity extends Activity {

    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private JmgoBridge previewBridge;
    private String appVersion = "1.2.0";
    private boolean mainUiBuilt = false;

    // Disclaimer screen views
    private TextView discTitleView;
    private TextView discBodyView;
    private Button discAcceptBtn;
    private Button discDeclineBtn;
    private Button discLangBtn;

    // Main screen views
    private TextView titleView;
    private TextView connectionView;

    // Announcement banner views
    private LinearLayout announcementCard;
    private TextView announcementTitleView;
    private TextView announcementBodyView;
    private Button announcementDismissBtn;
    private GitHubClient.Announcement activeAnnouncement;

    // Update views
    private Button updateBannerBtn;
    private TextView updateNoteView;
    private GitHubClient.ReleaseInfo latestRelease;
    private boolean checkingUpdates = false;
    private boolean downloadingUpdate = false;
    private int downloadPct = -1;
    private boolean showUpToDateNote = false;
    private String lastUpdateError = null;
    private boolean showNeedPermNote = false;

    // Status & control views
    private TextView badgeView;
    private TextView laserLabelView;
    private TextView dmdLabelView;
    private TextView fanLabelView;
    private TextView modeLabelView;
    private TextView laserTempView;
    private TextView dmdTempView;
    private TextView fanSpeedView;
    private TextView modeView;
    private TextView detailTempView;
    private TextView footerView;

    private Button toggleBtn;
    private Button profileBtn;
    private Button autostartBtn;
    private Button toolsBtn;
    private Button langBtn;
    private Button checkUpdateBtn;

    // Optional live reference when Tools dialog is open
    private TextView dialogTestStatusView;
    private Button dialogFastCoolStopBtn;

    private boolean localTestRunning = false;
    private int testRemainingSec = 0;
    private int activeTestTarget = 0; // 1=fan1, 2=fan2, 3=both

    private final Runnable clearUpToDateTask = () -> {
        showUpToDateNote = false;
        if (mainUiBuilt) {
            refreshUpdateViews(Strings.resolveLang(MainActivity.this));
        }
    };

    private final Runnable testCountdownTask = new Runnable() {
        @Override
        public void run() {
            if (!localTestRunning) return;
            testRemainingSec--;
            if (testRemainingSec <= 0) {
                finishFanTest();
            } else {
                updateDialogTestStatus(Strings.resolveLang(MainActivity.this));
                refreshUi();
                uiHandler.postDelayed(this, 1000L);
            }
        }
    };

    private final Runnable refreshTask = new Runnable() {
        @Override
        public void run() {
            if (!mainUiBuilt) return;
            refreshUi();
            long nextMs = (FanControlService.isFastCoolActive()
                    || FanControlService.getStartupDelayRemainingSec() > 0
                    || localTestRunning) ? 1000L : 1500L;
            uiHandler.postDelayed(this, nextMs);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        appVersion = resolveAppVersion();

        if (!FanPrefs.isDisclaimerAccepted(this)) {
            buildDisclaimerUi();
        } else {
            enterMainScreen();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!mainUiBuilt) return;

        if (previewBridge != null && !previewBridge.isConnected()) {
            previewBridge.connect();
        }
        if (showNeedPermNote && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && getPackageManager().canRequestPackageInstalls()) {
            showNeedPermNote = false;
        }
        uiHandler.removeCallbacks(refreshTask);
        uiHandler.post(refreshTask);
    }

    @Override
    protected void onPause() {
        super.onPause();
        uiHandler.removeCallbacks(refreshTask);
    }

    @Override
    protected void onDestroy() {
        uiHandler.removeCallbacksAndMessages(null);
        if (localTestRunning) {
            finishFanTest();
        }
        if (previewBridge != null) {
            previewBridge.disconnect();
        }
        super.onDestroy();
    }

    private String resolveAppVersion() {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            if (pi != null && pi.versionName != null && !pi.versionName.isEmpty()) {
                return pi.versionName;
            }
        } catch (Exception ignored) {
        }
        return "1.2.0";
    }

    // -------------------------------------------------------------------------
    // First-Launch Mandatory Disclaimer UI
    // -------------------------------------------------------------------------

    private void buildDisclaimerUi() {
        String l = Strings.resolveLang(this);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#0B1120"));
        scroll.setFillViewport(true);

        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setGravity(Gravity.CENTER);
        outer.setPadding(dp(52), dp(24), dp(52), dp(24));
        scroll.addView(outer);

        LinearLayout card = makeStyledCard("#131C31", "#F59E0B", 2);
        card.setPadding(dp(26), dp(20), dp(26), dp(20));
        outer.addView(card, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(topRow, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        discTitleView = new TextView(this);
        discTitleView.setText(Strings.disclaimerTitle(l));
        discTitleView.setTextColor(Color.parseColor("#FBBF24"));
        discTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        discTitleView.setTypeface(Typeface.DEFAULT_BOLD);
        topRow.addView(discTitleView, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        discLangBtn = makeTvButton(Strings.btnLanguage(l, FanPrefs.getLanguage(this)), "#1E293B", "#334155");
        discLangBtn.setPadding(dp(12), 0, dp(12), 0);
        applyLanguageButtonLook(discLangBtn, l, FanPrefs.getLanguage(this));
        discLangBtn.setOnClickListener(v -> showLanguageDialog(true));
        LinearLayout.LayoutParams langLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(40));
        langLp.leftMargin = dp(14);
        topRow.addView(discLangBtn, langLp);

        discBodyView = new TextView(this);
        discBodyView.setText(Strings.disclaimerBody(l));
        discBodyView.setTextColor(Color.parseColor("#E2E8F0"));
        discBodyView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        discBodyView.setLineSpacing(dp(3), 1.0f);
        LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        bodyLp.topMargin = dp(16);
        card.addView(discBodyView, bodyLp);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = dp(20);
        card.addView(btnRow, rowLp);

        discAcceptBtn = makeTvButton(Strings.disclaimerAccept(l), "#15803D", "#16A34A");
        discAcceptBtn.setOnClickListener(v -> {
            FanPrefs.setDisclaimerAccepted(this);
            enterMainScreen();
        });
        LinearLayout.LayoutParams accLp = new LinearLayout.LayoutParams(0, dp(48), 1.3f);
        accLp.rightMargin = dp(10);
        btnRow.addView(discAcceptBtn, accLp);

        discDeclineBtn = makeTvButton(Strings.disclaimerDecline(l), "#7F1D1D", "#B91C1C");
        discDeclineBtn.setOnClickListener(v -> finish());
        LinearLayout.LayoutParams decLp = new LinearLayout.LayoutParams(0, dp(48), 1f);
        decLp.leftMargin = dp(10);
        btnRow.addView(discDeclineBtn, decLp);

        setContentView(scroll);
        discAcceptBtn.requestFocus();
    }

    private void refreshDisclaimerTexts() {
        String l = Strings.resolveLang(this);
        if (discTitleView != null) discTitleView.setText(Strings.disclaimerTitle(l));
        if (discBodyView != null) discBodyView.setText(Strings.disclaimerBody(l));
        if (discAcceptBtn != null) discAcceptBtn.setText(Strings.disclaimerAccept(l));
        if (discDeclineBtn != null) discDeclineBtn.setText(Strings.disclaimerDecline(l));
        if (discLangBtn != null) applyLanguageButtonLook(discLangBtn, l, FanPrefs.getLanguage(this));
    }

    // -------------------------------------------------------------------------
    // Compact No-Scroll Main Screen (Fits comfortably within 960x540dp TV viewport)
    // -------------------------------------------------------------------------

    private void enterMainScreen() {
        if (previewBridge == null) {
            previewBridge = new JmgoBridge(this, (connected, err) -> uiHandler.post(this::refreshUi));
        }
        previewBridge.connect();

        buildMainUi();
        mainUiBuilt = true;

        if (FanPrefs.isEnabled(this) && !FanControlService.isRunning) {
            FanControlService.start(this);
        }

        uiHandler.removeCallbacks(refreshTask);
        uiHandler.post(refreshTask);

        checkUpdates(false);
        loadAnnouncement();
    }

    private void buildMainUi() {
        String l = Strings.resolveLang(this);
        FanCurve curve = FanCurve.forContext(this);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#0B1120"));
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(38), dp(16), dp(38), dp(14));
        scroll.addView(root);

        // 1) Header Row
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        titleView = new TextView(this);
        titleView.setText(Strings.appTitle(l, appVersion));
        titleView.setTextColor(Color.parseColor("#F8FAFC"));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(titleView, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        connectionView = new TextView(this);
        connectionView.setText(Strings.connecting(l));
        connectionView.setTextColor(Color.parseColor("#94A3B8"));
        connectionView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        header.addView(connectionView);
        root.addView(header);

        // 2) Optional Remote Announcement Banner (GONE by default)
        announcementCard = makeStyledCard("#0F243E", "#38BDF8", 2);
        announcementCard.setOrientation(LinearLayout.HORIZONTAL);
        announcementCard.setGravity(Gravity.CENTER_VERTICAL);
        announcementCard.setPadding(dp(16), dp(10), dp(16), dp(10));
        announcementCard.setVisibility(View.GONE);
        LinearLayout.LayoutParams annLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        annLp.topMargin = dp(8);
        root.addView(announcementCard, annLp);

        LinearLayout annTextCol = new LinearLayout(this);
        annTextCol.setOrientation(LinearLayout.VERTICAL);
        announcementCard.addView(annTextCol, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        announcementTitleView = new TextView(this);
        announcementTitleView.setTextColor(Color.parseColor("#38BDF8"));
        announcementTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        announcementTitleView.setTypeface(Typeface.DEFAULT_BOLD);
        annTextCol.addView(announcementTitleView);

        announcementBodyView = new TextView(this);
        announcementBodyView.setTextColor(Color.parseColor("#E2E8F0"));
        announcementBodyView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        LinearLayout.LayoutParams abLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        abLp.topMargin = dp(2);
        annTextCol.addView(announcementBodyView, abLp);

        announcementDismissBtn = makeTvButton(Strings.btnDismissAnnouncement(l), "#1E293B", "#334155");
        announcementDismissBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        announcementDismissBtn.setPadding(dp(12), 0, dp(12), 0);
        announcementDismissBtn.setOnClickListener(v -> onDismissAnnouncementClicked());
        LinearLayout.LayoutParams adLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(36));
        adLp.leftMargin = dp(12);
        announcementCard.addView(announcementDismissBtn, adLp);

        // 3) Optional Update Banner (GONE by default)
        updateBannerBtn = makeTvButton("", "#1D4ED8", "#2563EB");
        updateBannerBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        updateBannerBtn.setVisibility(View.GONE);
        updateBannerBtn.setOnClickListener(v -> onUpdateBannerClicked());
        LinearLayout.LayoutParams ubLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(42));
        ubLp.topMargin = dp(8);
        root.addView(updateBannerBtn, ubLp);

        updateNoteView = new TextView(this);
        updateNoteView.setVisibility(View.GONE);
        updateNoteView.setTextColor(Color.parseColor("#FBBF24"));
        updateNoteView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        LinearLayout.LayoutParams unLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        unLp.topMargin = dp(4);
        root.addView(updateNoteView, unLp);

        // 4) Status Card (compact)
        LinearLayout statusCard = makeCard("#131C31");
        statusCard.setPadding(dp(16), dp(12), dp(16), dp(12));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = dp(10);
        root.addView(statusCard, cardLp);

        badgeView = new TextView(this);
        badgeView.setTextColor(Color.WHITE);
        badgeView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        badgeView.setTypeface(Typeface.DEFAULT_BOLD);
        badgeView.setPadding(dp(14), dp(6), dp(14), dp(6));
        statusCard.addView(badgeView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout metricsRow = new LinearLayout(this);
        metricsRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        mLp.topMargin = dp(10);
        statusCard.addView(metricsRow, mLp);

        TextView[] tLaser = addMetricTile(metricsRow, Strings.metricLaserMax(l), "-- °C");
        laserLabelView = tLaser[0]; laserTempView = tLaser[1];

        TextView[] tDmd = addMetricTile(metricsRow, Strings.metricDmd(l), "-- °C");
        dmdLabelView = tDmd[0]; dmdTempView = tDmd[1];

        TextView[] tFan = addMetricTile(metricsRow, Strings.metricFans(l), "--% / --%");
        fanLabelView = tFan[0]; fanSpeedView = tFan[1];

        TextView[] tMode = addMetricTile(metricsRow, Strings.metricController(l), "--");
        modeLabelView = tMode[0]; modeView = tMode[1];

        detailTempView = new TextView(this);
        detailTempView.setText(Strings.sensorPlaceholder(l));
        detailTempView.setTextColor(Color.parseColor("#94A3B8"));
        detailTempView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dLp.topMargin = dp(8);
        statusCard.addView(detailTempView, dLp);

        // 5) Controls Card (compact 3-row layout)
        LinearLayout controlsCard = makeCard("#131C31");
        controlsCard.setPadding(dp(16), dp(12), dp(16), dp(12));
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cLp.topMargin = dp(10);
        root.addView(controlsCard, cLp);

        toggleBtn = makeTvButton(Strings.btnEnable(l, curve), "#15803D", "#16A34A");
        toggleBtn.setOnClickListener(v -> onToggleClicked());
        controlsCard.addView(toggleBtn, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(48)));

        // Sub-Row A: Profile | Autostart on Power-On | Fast Cooling & Fan Test
        LinearLayout rowA = new LinearLayout(this);
        rowA.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rALp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rALp.topMargin = dp(9);
        controlsCard.addView(rowA, rALp);

        profileBtn = makeTvButton(Strings.btnProfile(l, FanPrefs.getProfile(this)), "#1E293B", "#334155");
        profileBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        profileBtn.setOnClickListener(v -> showProfileDialog());
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        pLp.rightMargin = dp(6);
        rowA.addView(profileBtn, pLp);

        autostartBtn = makeTvButton(Strings.btnAutostart(l, FanPrefs.getAutostartDelaySec(this)), "#1E293B", "#334155");
        autostartBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        autostartBtn.setOnClickListener(v -> showAutostartDialog());
        LinearLayout.LayoutParams aLp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        aLp.leftMargin = dp(4);
        aLp.rightMargin = dp(4);
        rowA.addView(autostartBtn, aLp);

        toolsBtn = makeTvButton(Strings.btnTools(l, FanControlService.getFastCoolRemainingSec()), "#1E293B", "#0284C7");
        toolsBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        toolsBtn.setOnClickListener(v -> showToolsDialog());
        LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        tLp.leftMargin = dp(6);
        rowA.addView(toolsBtn, tLp);

        // Sub-Row B: Language (with Flag) | Check for Updates
        LinearLayout rowB = new LinearLayout(this);
        rowB.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rBLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rBLp.topMargin = dp(8);
        controlsCard.addView(rowB, rBLp);

        langBtn = makeTvButton(Strings.btnLanguage(l, FanPrefs.getLanguage(this)), "#1E293B", "#334155");
        langBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        langBtn.setPadding(dp(14), 0, dp(14), 0);
        applyLanguageButtonLook(langBtn, l, FanPrefs.getLanguage(this));
        langBtn.setOnClickListener(v -> showLanguageDialog(false));
        LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(0, dp(42), 1f);
        lLp.rightMargin = dp(6);
        rowB.addView(langBtn, lLp);

        checkUpdateBtn = makeTvButton(Strings.btnCheckUpdate(l, false, null), "#1E293B", "#334155");
        checkUpdateBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        checkUpdateBtn.setOnClickListener(v -> onCheckUpdateClicked());
        LinearLayout.LayoutParams uLp = new LinearLayout.LayoutParams(0, dp(42), 1f);
        uLp.leftMargin = dp(6);
        rowB.addView(checkUpdateBtn, uLp);

        // 6) Always-Visible Active Curve Footer (2 crisp lines, no scrolling needed!)
        footerView = new TextView(this);
        footerView.setText(Strings.safetyFooter(l, curve));
        footerView.setTextColor(Color.parseColor("#94A3B8"));
        footerView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        footerView.setLineSpacing(dp(2), 1.0f);
        LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        fLp.topMargin = dp(10);
        root.addView(footerView, fLp);

        setContentView(scroll);
        toggleBtn.requestFocus();
    }

    // -------------------------------------------------------------------------
    // Dialog 1: Sensitivity Profile Picker
    // -------------------------------------------------------------------------

    private void showProfileDialog() {
        String l = Strings.resolveLang(this);
        int current = FanPrefs.getProfile(this);

        final Dialog dialog = createTvDialog();
        ScrollView scroll = new ScrollView(this);
        LinearLayout card = makeStyledCard("#0F172A", "#38BDF8", 2);
        card.setPadding(dp(22), dp(16), dp(22), dp(16));
        scroll.addView(card, new LinearLayout.LayoutParams(dp(590), LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView header = makeDialogTitle(Strings.profileDialogTitle(l));
        card.addView(header);

        int[] profiles = new int[]{
                FanPrefs.PROFILE_COOL,
                FanPrefs.PROFILE_BALANCED,
                FanPrefs.PROFILE_EXTRA_QUIET,
                FanPrefs.PROFILE_EXPERT
        };

        View focusTarget = null;
        for (int p : profiles) {
            boolean selected = (p == current);
            FanCurve c = FanCurve.forProfile(this, p);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(14), dp(10), dp(14), dp(10));
            row.setClickable(true);
            row.setFocusable(true);
            row.setFocusableInTouchMode(true);
            styleDialogOption(row, selected);

            LinearLayout textCol = new LinearLayout(this);
            textCol.setOrientation(LinearLayout.VERTICAL);
            row.addView(textCol, new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            String titleStr = Strings.profileName(l, p);
            if (p == FanPrefs.PROFILE_BALANCED) {
                titleStr += "  (" + Strings.profileBadgeDefault(l) + ")";
            }
            TextView nameView = new TextView(this);
            nameView.setText(titleStr);
            nameView.setTextColor(Color.parseColor("#F8FAFC"));
            nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            nameView.setTypeface(Typeface.DEFAULT_BOLD);
            textCol.addView(nameView);

            TextView descView = new TextView(this);
            descView.setText(c.formatShortSummary(Strings.modeStockAutoShort(l)));
            descView.setTextColor(Color.parseColor("#94A3B8"));
            descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            dLp.topMargin = dp(2);
            textCol.addView(descView, dLp);

            if (selected) {
                TextView check = new TextView(this);
                check.setText("✓");
                check.setTextColor(Color.parseColor("#4ADE80"));
                check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
                check.setTypeface(Typeface.DEFAULT_BOLD);
                LinearLayout.LayoutParams chkLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                chkLp.leftMargin = dp(10);
                row.addView(check, chkLp);
                focusTarget = row;
            }

            final int chosen = p;
            row.setOnClickListener(v -> {
                FanPrefs.setProfile(this, chosen);
                FanControlService.refreshNow(this);
                refreshUi();
                dialog.dismiss();
            });

            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rLp.topMargin = dp(7);
            card.addView(row, rLp);
        }

        Button editExpertBtn = makeTvButton(Strings.btnEditExpert(l), "#1D4ED8", "#2563EB");
        editExpertBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        editExpertBtn.setOnClickListener(v -> {
            dialog.dismiss();
            showExpertCurveDialog();
        });
        LinearLayout.LayoutParams eLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(44));
        eLp.topMargin = dp(12);
        card.addView(editExpertBtn, eLp);

        dialog.setContentView(scroll);
        dialog.show();
        if (focusTarget != null) focusTarget.requestFocus();
    }

    // -------------------------------------------------------------------------
    // Dialog 2: Expert Custom Curve Editor (with hard safety ceilings)
    // -------------------------------------------------------------------------

    private void showExpertCurveDialog() {
        String l = Strings.resolveLang(this);

        // Mutable working state
        final int[] qF1 = {FanPrefs.getExpQuietFan1(this)};
        final int[] qF2 = {FanPrefs.getExpQuietFan2(this)};
        final boolean[] midEn = {FanPrefs.isExpMidEnabled(this)};
        final int[] midT = {FanPrefs.getExpMidTemp(this)};
        final int[] midF1 = {FanPrefs.getExpMidFan1(this)};
        final int[] midF2 = {FanPrefs.getExpMidFan2(this)};
        final boolean[] highEn = {FanPrefs.isExpHighEnabled(this)};
        final int[] highT = {FanPrefs.getExpHighTemp(this)};
        final int[] highF1 = {FanPrefs.getExpHighFan1(this)};
        final int[] highF2 = {FanPrefs.getExpHighFan2(this)};
        final int[] handoffT = {FanPrefs.getExpHandoffTemp(this)};

        final Dialog dialog = createTvDialog();
        ScrollView scroll = new ScrollView(this);
        LinearLayout card = makeStyledCard("#0F172A", "#38BDF8", 2);
        card.setPadding(dp(20), dp(14), dp(20), dp(14));
        scroll.addView(card, new LinearLayout.LayoutParams(dp(690), LinearLayout.LayoutParams.WRAP_CONTENT));

        card.addView(makeDialogTitle(Strings.expertDialogTitle(l)));

        // Live preview banner
        final TextView previewView = new TextView(this);
        previewView.setTextColor(Color.parseColor("#38BDF8"));
        previewView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        previewView.setTypeface(Typeface.DEFAULT_BOLD);
        previewView.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable prevBg = new GradientDrawable();
        prevBg.setColor(Color.parseColor("#131C31"));
        prevBg.setCornerRadius(dp(8));
        prevBg.setStroke(dp(1), Color.parseColor("#1E3A5F"));
        previewView.setBackground(prevBg);
        LinearLayout.LayoutParams pvLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        pvLp.topMargin = dp(4);
        pvLp.bottomMargin = dp(8);
        card.addView(previewView, pvLp);

        // References updated on every change
        final TextView[] qF1Val = new TextView[1], qF2Val = new TextView[1];
        final Button[] midToggleBtn = new Button[1];
        final TextView[] midTVal = new TextView[1], midF1Val = new TextView[1], midF2Val = new TextView[1];
        final LinearLayout[] midControlsWrap = new LinearLayout[1];
        final Button[] highToggleBtn = new Button[1];
        final TextView[] highTVal = new TextView[1], highF1Val = new TextView[1], highF2Val = new TextView[1];
        final LinearLayout[] highControlsWrap = new LinearLayout[1];
        final TextView[] hoTVal = new TextView[1];

        final Runnable syncViews = () -> {
            // Keep temperatures strictly monotonic & safely clamped
            handoffT[0] = clamp(handoffT[0], 43, FanPrefs.MAX_HANDOFF_TEMP_C);
            highT[0] = clamp(highT[0], FanPrefs.MIN_TEMP_C + 1, handoffT[0] - 1);
            int maxMid = highEn[0] ? (highT[0] - 1) : (handoffT[0] - 1);
            midT[0] = clamp(midT[0], FanPrefs.MIN_TEMP_C, maxMid);

            qF1[0] = clamp(qF1[0], FanPrefs.MIN_FAN1, FanPrefs.MAX_FAN);
            qF2[0] = clamp(qF2[0], FanPrefs.MIN_FAN2, FanPrefs.MAX_FAN);
            midF1[0] = clamp(midF1[0], FanPrefs.MIN_FAN1, FanPrefs.MAX_FAN);
            midF2[0] = clamp(midF2[0], FanPrefs.MIN_FAN2, FanPrefs.MAX_FAN);
            highF1[0] = clamp(highF1[0], FanPrefs.MIN_FAN1, FanPrefs.MAX_FAN);
            highF2[0] = clamp(highF2[0], FanPrefs.MIN_FAN2, FanPrefs.MAX_FAN);

            qF1Val[0].setText("F1: " + qF1[0] + "%");
            qF2Val[0].setText("F2: " + qF2[0] + "%");

            midToggleBtn[0].setText(midEn[0] ? Strings.expertStateOn(l) : Strings.expertStateSkip(l));
            styleTvButton(midToggleBtn[0], midEn[0] ? "#15803D" : "#334155", midEn[0] ? "#16A34A" : "#475569");
            midTVal[0].setText("≥ " + midT[0] + "°C");
            midF1Val[0].setText("F1: " + midF1[0] + "%");
            midF2Val[0].setText("F2: " + midF2[0] + "%");
            midControlsWrap[0].setAlpha(midEn[0] ? 1.0f : 0.35f);

            highToggleBtn[0].setText(highEn[0] ? Strings.expertStateOn(l) : Strings.expertStateSkip(l));
            styleTvButton(highToggleBtn[0], highEn[0] ? "#15803D" : "#334155", highEn[0] ? "#16A34A" : "#475569");
            highTVal[0].setText("≥ " + highT[0] + "°C");
            highF1Val[0].setText("F1: " + highF1[0] + "%");
            highF2Val[0].setText("F2: " + highF2[0] + "%");
            highControlsWrap[0].setAlpha(highEn[0] ? 1.0f : 0.35f);

            hoTVal[0].setText("≥ " + handoffT[0] + "°C");

            FanCurve preview = new FanCurve(
                    FanPrefs.PROFILE_EXPERT,
                    qF1[0], qF2[0],
                    midEn[0], midT[0], midF1[0], midF2[0],
                    highEn[0], highT[0], highF1[0], highF2[0],
                    handoffT[0], 55.0, 60.0);
            previewView.setText(preview.formatShortSummary(Strings.modeStockAutoShort(l)));
        };

        // Row 1: Tier 1 Quiet
        LinearLayout r1 = makeExpertRowContainer(card, Strings.expertTierQuiet(l));
        qF1Val[0] = addStepper(r1, () -> { qF1[0]--; syncViews.run(); }, () -> { qF1[0]++; syncViews.run(); });
        qF2Val[0] = addStepper(r1, () -> { qF2[0]--; syncViews.run(); }, () -> { qF2[0]++; syncViews.run(); });

        // Row 2: Tier 2 Middle (Optional)
        LinearLayout r2 = makeExpertRowContainer(card, Strings.expertTierMid(l));
        midToggleBtn[0] = makeSmallBtn("", "#15803D", "#16A34A");
        midToggleBtn[0].setOnClickListener(v -> { midEn[0] = !midEn[0]; syncViews.run(); });
        LinearLayout.LayoutParams mtLp = new LinearLayout.LayoutParams(dp(116), dp(34));
        mtLp.rightMargin = dp(8);
        r2.addView(midToggleBtn[0], mtLp);

        midControlsWrap[0] = new LinearLayout(this);
        midControlsWrap[0].setOrientation(LinearLayout.HORIZONTAL);
        midControlsWrap[0].setGravity(Gravity.CENTER_VERTICAL);
        r2.addView(midControlsWrap[0]);
        midTVal[0] = addStepper(midControlsWrap[0], () -> { midT[0]--; syncViews.run(); }, () -> { midT[0]++; syncViews.run(); });
        midF1Val[0] = addStepper(midControlsWrap[0], () -> { midF1[0]--; syncViews.run(); }, () -> { midF1[0]++; syncViews.run(); });
        midF2Val[0] = addStepper(midControlsWrap[0], () -> { midF2[0]--; syncViews.run(); }, () -> { midF2[0]++; syncViews.run(); });

        // Row 3: Tier 3 Standard (Optional)
        LinearLayout r3 = makeExpertRowContainer(card, Strings.expertTierHigh(l));
        highToggleBtn[0] = makeSmallBtn("", "#15803D", "#16A34A");
        highToggleBtn[0].setOnClickListener(v -> { highEn[0] = !highEn[0]; syncViews.run(); });
        LinearLayout.LayoutParams htLp = new LinearLayout.LayoutParams(dp(116), dp(34));
        htLp.rightMargin = dp(8);
        r3.addView(highToggleBtn[0], htLp);

        highControlsWrap[0] = new LinearLayout(this);
        highControlsWrap[0].setOrientation(LinearLayout.HORIZONTAL);
        highControlsWrap[0].setGravity(Gravity.CENTER_VERTICAL);
        r3.addView(highControlsWrap[0]);
        highTVal[0] = addStepper(highControlsWrap[0], () -> { highT[0]--; syncViews.run(); }, () -> { highT[0]++; syncViews.run(); });
        highF1Val[0] = addStepper(highControlsWrap[0], () -> { highF1[0]--; syncViews.run(); }, () -> { highF1[0]++; syncViews.run(); });
        highF2Val[0] = addStepper(highControlsWrap[0], () -> { highF2[0]--; syncViews.run(); }, () -> { highF2[0]++; syncViews.run(); });

        // Row 4: Stock Auto Handoff (max 52°C)
        LinearLayout r4 = makeExpertRowContainer(card, Strings.expertHandoff(l));
        hoTVal[0] = addStepper(r4, () -> { handoffT[0]--; syncViews.run(); }, () -> { handoffT[0]++; syncViews.run(); });

        // Safety note
        TextView note = new TextView(this);
        note.setText(Strings.expertSafetyNote(l));
        note.setTextColor(Color.parseColor("#FBBF24"));
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nLp.topMargin = dp(8);
        card.addView(note, nLp);

        // Action Buttons Row
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        actLp.topMargin = dp(12);
        card.addView(actions, actLp);

        Button resetBtn = makeTvButton(Strings.btnReset(l), "#1E293B", "#334155");
        resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        resetBtn.setOnClickListener(v -> {
            qF1[0] = 20; qF2[0] = 25;
            midEn[0] = true; midT[0] = 45; midF1[0] = 25; midF2[0] = 30;
            highEn[0] = true; highT[0] = 48; highF1[0] = 30; highF2[0] = 35;
            handoffT[0] = 51;
            syncViews.run();
        });
        LinearLayout.LayoutParams rsLp = new LinearLayout.LayoutParams(0, dp(42), 0.9f);
        rsLp.rightMargin = dp(6);
        actions.addView(resetBtn, rsLp);

        Button closeBtn = makeTvButton(Strings.btnClose(l), "#334155", "#475569");
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        LinearLayout.LayoutParams clLp = new LinearLayout.LayoutParams(0, dp(42), 0.8f);
        clLp.leftMargin = dp(4);
        clLp.rightMargin = dp(4);
        actions.addView(closeBtn, clLp);

        Button saveBtn = makeTvButton(Strings.btnSave(l), "#15803D", "#16A34A");
        saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        saveBtn.setOnClickListener(v -> {
            FanPrefs.saveExpertCurve(this,
                    qF1[0], qF2[0],
                    midEn[0], midT[0], midF1[0], midF2[0],
                    highEn[0], highT[0], highF1[0], highF2[0],
                    handoffT[0]);
            FanPrefs.setProfile(this, FanPrefs.PROFILE_EXPERT);
            FanControlService.refreshNow(this);
            refreshUi();
            dialog.dismiss();
        });
        LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams(0, dp(42), 1.3f);
        svLp.leftMargin = dp(6);
        actions.addView(saveBtn, svLp);

        syncViews.run();
        dialog.setContentView(scroll);
        dialog.show();
        saveBtn.requestFocus();
    }

    private LinearLayout makeExpertRowContainer(LinearLayout parent, String labelText) {
        LinearLayout box = makeCard("#131C31");
        box.setPadding(dp(12), dp(8), dp(12), dp(8));
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        bLp.topMargin = dp(6);
        parent.addView(box, bLp);

        TextView lbl = new TextView(this);
        lbl.setText(labelText);
        lbl.setTextColor(Color.parseColor("#CBD5E1"));
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        lbl.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(lbl);

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cLp.topMargin = dp(5);
        box.addView(controls, cLp);
        return controls;
    }

    private TextView addStepper(LinearLayout parent, Runnable onMinus, Runnable onPlus) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.HORIZONTAL);
        wrap.setGravity(Gravity.CENTER_VERTICAL);

        Button minus = makeSmallBtn("−", "#1E293B", "#0284C7");
        minus.setOnClickListener(v -> onMinus.run());
        wrap.addView(minus, new LinearLayout.LayoutParams(dp(36), dp(34)));

        TextView val = new TextView(this);
        val.setTextColor(Color.parseColor("#F8FAFC"));
        val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        val.setTypeface(Typeface.DEFAULT_BOLD);
        val.setGravity(Gravity.CENTER);
        wrap.addView(val, new LinearLayout.LayoutParams(dp(72), LinearLayout.LayoutParams.WRAP_CONTENT));

        Button plus = makeSmallBtn("+", "#1E293B", "#0284C7");
        plus.setOnClickListener(v -> onPlus.run());
        wrap.addView(plus, new LinearLayout.LayoutParams(dp(36), dp(34)));

        LinearLayout.LayoutParams wLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        wLp.rightMargin = dp(12);
        parent.addView(wrap, wLp);
        return val;
    }

    // -------------------------------------------------------------------------
    // Dialog 3: Autostart on Power-On (Off / Immediate / 15s / 30s / 60s)
    // -------------------------------------------------------------------------

    private void showAutostartDialog() {
        String l = Strings.resolveLang(this);
        int current = FanPrefs.getAutostartDelaySec(this);

        final Dialog dialog = createTvDialog();
        ScrollView scroll = new ScrollView(this);
        LinearLayout card = makeStyledCard("#0F172A", "#38BDF8", 2);
        card.setPadding(dp(22), dp(18), dp(22), dp(18));
        scroll.addView(card, new LinearLayout.LayoutParams(dp(490), LinearLayout.LayoutParams.WRAP_CONTENT));

        card.addView(makeDialogTitle(Strings.autostartDialogTitle(l)));

        TextView note = new TextView(this);
        note.setText(Strings.autostartDialogNote(l));
        note.setTextColor(Color.parseColor("#94A3B8"));
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nLp.bottomMargin = dp(8);
        card.addView(note, nLp);

        int[] modes = new int[]{
                FanPrefs.AUTOSTART_OFF,
                FanPrefs.AUTOSTART_IMMEDIATE,
                FanPrefs.AUTOSTART_15S,
                FanPrefs.AUTOSTART_30S,
                FanPrefs.AUTOSTART_60S
        };

        View focusTarget = null;
        for (int m : modes) {
            boolean selected = (m == current);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(14), dp(10), dp(14), dp(10));
            row.setClickable(true);
            row.setFocusable(true);
            row.setFocusableInTouchMode(true);
            styleDialogOption(row, selected);

            TextView nameView = new TextView(this);
            nameView.setText(Strings.autostartOptionLabel(l, m));
            nameView.setTextColor(selected ? Color.parseColor("#F8FAFC") : Color.parseColor("#E2E8F0"));
            nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            nameView.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            row.addView(nameView, new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            if (selected) {
                TextView check = new TextView(this);
                check.setText("✓");
                check.setTextColor(Color.parseColor("#4ADE80"));
                check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
                check.setTypeface(Typeface.DEFAULT_BOLD);
                row.addView(check);
                focusTarget = row;
            }

            final int chosen = m;
            row.setOnClickListener(v -> {
                FanPrefs.setAutostartDelaySec(this, chosen);
                refreshUi();
                dialog.dismiss();
            });

            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rLp.topMargin = dp(6);
            card.addView(row, rLp);
        }

        dialog.setContentView(scroll);
        dialog.show();
        if (focusTarget != null) focusTarget.requestFocus();
    }

    // -------------------------------------------------------------------------
    // Dialog 4: Fast Cooling & Individual Fan Test
    // -------------------------------------------------------------------------

    private void showToolsDialog() {
        String l = Strings.resolveLang(this);

        final Dialog dialog = createTvDialog();
        ScrollView scroll = new ScrollView(this);
        LinearLayout card = makeStyledCard("#0F172A", "#38BDF8", 2);
        card.setPadding(dp(22), dp(18), dp(22), dp(18));
        scroll.addView(card, new LinearLayout.LayoutParams(dp(580), LinearLayout.LayoutParams.WRAP_CONTENT));

        card.addView(makeDialogTitle(Strings.toolsDialogTitle(l)));

        // Fast Cooling Section
        TextView fcHeader = new TextView(this);
        fcHeader.setText(Strings.fastCoolHeader(l));
        fcHeader.setTextColor(Color.parseColor("#CBD5E1"));
        fcHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        card.addView(fcHeader);

        int fcRem = FanControlService.getFastCoolRemainingSec();
        dialogFastCoolStopBtn = makeTvButton(Strings.btnFastCoolStop(l, fcRem), "#B91C1C", "#DC2626");
        dialogFastCoolStopBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        dialogFastCoolStopBtn.setVisibility(fcRem > 0 ? View.VISIBLE : View.GONE);
        dialogFastCoolStopBtn.setOnClickListener(v -> {
            FanControlService.stopFastCool(this);
            uiHandler.postDelayed(this::refreshUi, 300L);
            dialog.dismiss();
        });
        LinearLayout.LayoutParams stopLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(44));
        stopLp.topMargin = dp(8);
        card.addView(dialogFastCoolStopBtn, stopLp);

        Button fcStartBtn = makeTvButton(Strings.btnFastCoolStart(l), "#0369A1", "#0284C7");
        fcStartBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        fcStartBtn.setOnClickListener(v -> {
            cancelLocalTestIfRunning();
            FanControlService.startFastCool(this, 180);
            uiHandler.postDelayed(this::refreshUi, 300L);
            dialog.dismiss();
        });
        LinearLayout.LayoutParams fcLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(44));
        fcLp.topMargin = dp(8);
        card.addView(fcStartBtn, fcLp);

        // Divider
        View div = new View(this);
        div.setBackgroundColor(Color.parseColor("#1E293B"));
        LinearLayout.LayoutParams dvLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        dvLp.topMargin = dp(14);
        dvLp.bottomMargin = dp(12);
        card.addView(div, dvLp);

        // Individual Fan Test Section (5 sec @ 75%)
        dialogTestStatusView = new TextView(this);
        dialogTestStatusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        updateDialogTestStatus(l);
        card.addView(dialogTestStatusView);

        LinearLayout testRow = new LinearLayout(this);
        testRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        trLp.topMargin = dp(8);
        card.addView(testRow, trLp);

        Button t1Btn = makeTvButton(Strings.btnTestFan1(l), "#1E293B", "#0284C7");
        t1Btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        t1Btn.setOnClickListener(v -> startFanTest(1, 75, 25, 5));
        LinearLayout.LayoutParams t1Lp = new LinearLayout.LayoutParams(0, dp(42), 1f);
        t1Lp.rightMargin = dp(6);
        testRow.addView(t1Btn, t1Lp);

        Button t2Btn = makeTvButton(Strings.btnTestFan2(l), "#1E293B", "#0284C7");
        t2Btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        t2Btn.setOnClickListener(v -> startFanTest(2, 20, 75, 5));
        LinearLayout.LayoutParams t2Lp = new LinearLayout.LayoutParams(0, dp(42), 1f);
        t2Lp.leftMargin = dp(3);
        t2Lp.rightMargin = dp(3);
        testRow.addView(t2Btn, t2Lp);

        Button tBothBtn = makeTvButton(Strings.btnTestBoth(l), "#1E293B", "#0284C7");
        tBothBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tBothBtn.setOnClickListener(v -> startFanTest(3, 75, 75, 5));
        LinearLayout.LayoutParams t3Lp = new LinearLayout.LayoutParams(0, dp(42), 1f);
        t3Lp.leftMargin = dp(6);
        testRow.addView(tBothBtn, t3Lp);

        Button closeBtn = makeTvButton(Strings.btnClose(l), "#334155", "#475569");
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        LinearLayout.LayoutParams clLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(40));
        clLp.topMargin = dp(14);
        card.addView(closeBtn, clLp);

        dialog.setOnDismissListener(d -> {
            dialogTestStatusView = null;
            dialogFastCoolStopBtn = null;
        });

        dialog.setContentView(scroll);
        dialog.show();
        if (fcRem > 0) {
            dialogFastCoolStopBtn.requestFocus();
        } else {
            fcStartBtn.requestFocus();
        }
    }

    // -------------------------------------------------------------------------
    // Dialog 5: Flag Language Picker
    // -------------------------------------------------------------------------

    private void showLanguageDialog(boolean isDisclaimer) {
        String l = Strings.resolveLang(this);
        String currentPref = FanPrefs.getLanguage(this);

        final Dialog dialog = createTvDialog();
        ScrollView scroll = new ScrollView(this);
        LinearLayout card = makeStyledCard("#0F172A", "#38BDF8", 2);
        card.setPadding(dp(22), dp(18), dp(22), dp(18));
        scroll.addView(card, new LinearLayout.LayoutParams(dp(440), LinearLayout.LayoutParams.WRAP_CONTENT));

        card.addView(makeDialogTitle(Strings.langDialogTitle(l)));

        final String[][] options = new String[][]{
                {FanPrefs.LANG_AUTO, Strings.langAutoOption(l)},
                {FanPrefs.LANG_EN, "English"},
                {FanPrefs.LANG_DE, "Deutsch"},
                {FanPrefs.LANG_FR, "Français"},
                {FanPrefs.LANG_ES, "Español"},
                {FanPrefs.LANG_TR, "Türkçe"},
                {FanPrefs.LANG_ZH, "中文"}
        };

        View focusTarget = null;
        for (String[] opt : options) {
            final String code = opt[0];
            final String label = opt[1];
            boolean selected = code.equals(currentPref);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(14), dp(9), dp(14), dp(9));
            row.setClickable(true);
            row.setFocusable(true);
            row.setFocusableInTouchMode(true);
            styleDialogOption(row, selected);

            ImageView flag = new ImageView(this);
            flag.setImageDrawable(new FlagDrawable(code, dp(34), dp(22), dp(4)));
            LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(dp(34), dp(22));
            fLp.rightMargin = dp(14);
            row.addView(flag, fLp);

            TextView nameView = new TextView(this);
            nameView.setText(label);
            nameView.setTextColor(selected ? Color.parseColor("#F8FAFC") : Color.parseColor("#E2E8F0"));
            nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            nameView.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            row.addView(nameView, new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            if (selected) {
                TextView check = new TextView(this);
                check.setText("✓");
                check.setTextColor(Color.parseColor("#4ADE80"));
                check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
                check.setTypeface(Typeface.DEFAULT_BOLD);
                row.addView(check);
                focusTarget = row;
            }

            row.setOnClickListener(v -> {
                FanPrefs.setLanguage(this, code);
                if (isDisclaimer) {
                    refreshDisclaimerTexts();
                } else {
                    FanControlService.refreshNow(this);
                    refreshUi();
                }
                dialog.dismiss();
            });

            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rLp.topMargin = dp(6);
            card.addView(row, rLp);
        }

        dialog.setContentView(scroll);
        dialog.show();
        if (focusTarget != null) focusTarget.requestFocus();
    }

    // -------------------------------------------------------------------------
    // Remote Announcements & GitHub Self-Updater
    // -------------------------------------------------------------------------

    private void loadAnnouncement() {
        GitHubClient.fetchAnnouncement(ann -> uiHandler.post(() -> {
            if (!mainUiBuilt) return;
            if (ann != null && !ann.id.equals(FanPrefs.getDismissedAnnouncementId(MainActivity.this))) {
                activeAnnouncement = ann;
            } else {
                activeAnnouncement = null;
            }
            refreshAnnouncementView(Strings.resolveLang(MainActivity.this));
        }));
    }

    private void onDismissAnnouncementClicked() {
        if (activeAnnouncement != null) {
            FanPrefs.setDismissedAnnouncementId(this, activeAnnouncement.id);
            activeAnnouncement = null;
        }
        refreshAnnouncementView(Strings.resolveLang(this));
        if (toggleBtn != null) toggleBtn.requestFocus();
    }

    private void refreshAnnouncementView(String l) {
        if (announcementCard == null) return;
        if (activeAnnouncement == null) {
            announcementCard.setVisibility(View.GONE);
            return;
        }

        String bgHex = "#0F243E";
        String strokeHex = "#38BDF8";
        String titleHex = "#38BDF8";
        if ("warning".equals(activeAnnouncement.type)) {
            bgHex = "#33240C";
            strokeHex = "#F59E0B";
            titleHex = "#FBBF24";
        } else if ("alert".equals(activeAnnouncement.type)) {
            bgHex = "#3B1219";
            strokeHex = "#EF4444";
            titleHex = "#F87171";
        }

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(bgHex));
        bg.setCornerRadius(dp(12));
        bg.setStroke(dp(2), Color.parseColor(strokeHex));
        announcementCard.setBackground(bg);

        String t = activeAnnouncement.getTitle(l);
        String b = activeAnnouncement.getBody(l);
        announcementTitleView.setText(t);
        announcementTitleView.setTextColor(Color.parseColor(titleHex));
        announcementTitleView.setVisibility(t.isEmpty() ? View.GONE : View.VISIBLE);

        announcementBodyView.setText(b);
        announcementBodyView.setVisibility(b.isEmpty() ? View.GONE : View.VISIBLE);

        announcementDismissBtn.setText(Strings.btnDismissAnnouncement(l));
        announcementCard.setVisibility(View.VISIBLE);
    }

    private void onCheckUpdateClicked() {
        if (checkingUpdates || downloadingUpdate) return;
        checkUpdates(true);
        loadAnnouncement();
    }

    private void checkUpdates(boolean manual) {
        checkingUpdates = true;
        showUpToDateNote = false;
        lastUpdateError = null;
        uiHandler.removeCallbacks(clearUpToDateTask);
        if (mainUiBuilt) refreshUpdateViews(Strings.resolveLang(this));

        GitHubClient.checkLatestRelease(appVersion, info -> uiHandler.post(() -> {
            checkingUpdates = false;
            if (!mainUiBuilt) return;

            if (info.error != null) {
                if (manual) lastUpdateError = info.error;
            } else if (info.hasUpdate) {
                latestRelease = info;
                lastUpdateError = null;
            } else {
                latestRelease = null;
                lastUpdateError = null;
                if (manual) {
                    showUpToDateNote = true;
                    uiHandler.postDelayed(clearUpToDateTask, 6000L);
                }
            }
            refreshUpdateViews(Strings.resolveLang(MainActivity.this));
        }));
    }

    private void onUpdateBannerClicked() {
        if (downloadingUpdate || latestRelease == null || !latestRelease.hasUpdate) return;
        String l = Strings.resolveLang(this);

        if (latestRelease.apkUrl == null || latestRelease.apkUrl.isEmpty()) {
            lastUpdateError = null;
            showNeedPermNote = false;
            updateNoteView.setText(Strings.updateAvailableManual(l, latestRelease.version));
            updateNoteView.setTextColor(Color.parseColor("#93C5FD"));
            updateNoteView.setVisibility(View.VISIBLE);
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && !getPackageManager().canRequestPackageInstalls()) {
            showNeedPermNote = true;
            lastUpdateError = null;
            refreshUpdateViews(l);
            try {
                Intent permIntent = new Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + getPackageName()));
                startActivity(permIntent);
            } catch (Exception ignored) {
            }
            return;
        }

        showNeedPermNote = false;
        lastUpdateError = null;
        downloadingUpdate = true;
        downloadPct = 0;
        refreshUpdateViews(l);

        GitHubClient.downloadUpdateApk(this, latestRelease.apkUrl, new GitHubClient.DownloadCallback() {
            @Override
            public void onProgress(int percent) {
                uiHandler.post(() -> {
                    downloadPct = percent;
                    if (mainUiBuilt) refreshUpdateViews(Strings.resolveLang(MainActivity.this));
                });
            }

            @Override
            public void onComplete(File apkFile, String error) {
                uiHandler.post(() -> {
                    downloadingUpdate = false;
                    downloadPct = -1;
                    if (!mainUiBuilt) return;
                    if (error != null || apkFile == null) {
                        lastUpdateError = error != null ? error : "Download failed";
                        refreshUpdateViews(Strings.resolveLang(MainActivity.this));
                        return;
                    }
                    lastUpdateError = null;
                    refreshUpdateViews(Strings.resolveLang(MainActivity.this));
                    launchApkInstaller();
                });
            }
        });
    }

    private void launchApkInstaller() {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(ApkFileProvider.getUpdateApkUri(), ApkFileProvider.APK_MIME);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Exception e) {
            lastUpdateError = e.getMessage() != null ? e.getMessage() : "Installer unavailable";
            refreshUpdateViews(Strings.resolveLang(this));
        }
    }

    private void refreshUpdateViews(String l) {
        if (checkUpdateBtn != null) {
            String note = showUpToDateNote ? Strings.updateUpToDate(l) : null;
            checkUpdateBtn.setText(Strings.btnCheckUpdate(l, checkingUpdates, note));
        }
        if (updateBannerBtn != null) {
            if (latestRelease != null && latestRelease.hasUpdate) {
                if (downloadingUpdate) {
                    updateBannerBtn.setText(Strings.updateDownloading(l, downloadPct));
                } else if (latestRelease.apkUrl != null) {
                    updateBannerBtn.setText(Strings.updateAvailable(l, latestRelease.version));
                } else {
                    updateBannerBtn.setText(Strings.updateAvailableManual(l, latestRelease.version));
                }
                updateBannerBtn.setVisibility(View.VISIBLE);
            } else {
                updateBannerBtn.setVisibility(View.GONE);
            }
        }
        if (updateNoteView != null) {
            if (showNeedPermNote) {
                updateNoteView.setText(Strings.updateNeedPermission(l));
                updateNoteView.setTextColor(Color.parseColor("#FBBF24"));
                updateNoteView.setVisibility(View.VISIBLE);
            } else if (lastUpdateError != null && !lastUpdateError.isEmpty()) {
                updateNoteView.setText(Strings.updateError(l, lastUpdateError));
                updateNoteView.setTextColor(Color.parseColor("#F87171"));
                updateNoteView.setVisibility(View.VISIBLE);
            } else {
                updateNoteView.setVisibility(View.GONE);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Main Fan Toggle & 5s Test Actions
    // -------------------------------------------------------------------------

    private void onToggleClicked() {
        cancelLocalTestIfRunning();
        boolean currentlyEnabled = FanPrefs.isEnabled(this);
        if (currentlyEnabled) {
            FanPrefs.setEnabled(this, false);
            FanControlService.stop(this);
            if (previewBridge != null && previewBridge.isConnected()) {
                previewBridge.restoreJmgoAuto();
            }
        } else {
            FanPrefs.setEnabled(this, true);
            FanControlService.start(this);
        }
        uiHandler.postDelayed(this::refreshUi, 350L);
    }

    private void cancelLocalTestIfRunning() {
        if (localTestRunning) {
            uiHandler.removeCallbacks(testCountdownTask);
            localTestRunning = false;
            activeTestTarget = 0;
            FanControlService.endTestPause();
            updateDialogTestStatus(Strings.resolveLang(this));
        }
    }

    private void startFanTest(int target, int fan1, int fan2, int seconds) {
        String l = Strings.resolveLang(this);
        if (previewBridge == null || !previewBridge.isConnected()) {
            if (dialogTestStatusView != null) {
                dialogTestStatusView.setText(Strings.testUnavailable(l));
                dialogTestStatusView.setTextColor(Color.parseColor("#F87171"));
            }
            return;
        }
        if (FanControlService.isFastCoolActive()) {
            FanControlService.stopFastCool(this);
        }
        uiHandler.removeCallbacks(testCountdownTask);
        localTestRunning = true;
        activeTestTarget = target;
        testRemainingSec = seconds;

        String name = getTestName(l, target);
        FanControlService.beginTestPause((seconds + 1) * 1000L, name);
        previewBridge.setCustomFanDuty(fan1, fan2);

        updateDialogTestStatus(l);
        refreshUi();
        uiHandler.postDelayed(testCountdownTask, 1000L);
    }

    private void finishFanTest() {
        uiHandler.removeCallbacks(testCountdownTask);
        localTestRunning = false;
        activeTestTarget = 0;
        FanControlService.endTestPause();
        if (FanControlService.isRunning && FanPrefs.isEnabled(this)) {
            FanControlService.refreshNow(this);
        } else if (previewBridge != null && previewBridge.isConnected()) {
            previewBridge.restoreJmgoAuto();
        }
        if (mainUiBuilt) {
            updateDialogTestStatus(Strings.resolveLang(this));
            uiHandler.postDelayed(this::refreshUi, 300L);
        }
    }

    private String getTestName(String l, int target) {
        if (target == 1) return Strings.testNameFan1(l);
        if (target == 2) return Strings.testNameFan2(l);
        return Strings.testNameBoth(l);
    }

    private void updateDialogTestStatus(String l) {
        if (dialogTestStatusView == null) return;
        if (localTestRunning) {
            dialogTestStatusView.setText(Strings.testHeaderRunning(l, getTestName(l, activeTestTarget), testRemainingSec));
            dialogTestStatusView.setTextColor(Color.parseColor("#38BDF8"));
        } else {
            dialogTestStatusView.setText(Strings.testHeaderIdle(l));
            dialogTestStatusView.setTextColor(Color.parseColor("#CBD5E1"));
        }
    }

    // -------------------------------------------------------------------------
    // Live UI Refresh
    // -------------------------------------------------------------------------

    private void refreshUi() {
        if (!mainUiBuilt) return;
        String l = Strings.resolveLang(this);
        Locale loc = Strings.localeFor(l);
        FanCurve curve = FanCurve.forContext(this);

        titleView.setText(Strings.appTitle(l, appVersion));
        laserLabelView.setText(Strings.metricLaserMax(l));
        dmdLabelView.setText(Strings.metricDmd(l));
        fanLabelView.setText(Strings.metricFans(l));
        modeLabelView.setText(Strings.metricController(l));
        footerView.setText(Strings.safetyFooter(l, curve));
        updateDialogTestStatus(l);
        refreshAnnouncementView(l);
        refreshUpdateViews(l);

        boolean enabledPref = FanPrefs.isEnabled(this);
        boolean serviceActive = FanControlService.isRunning;
        FanControlService.Status st = FanControlService.lastStatus;

        JmgoBridge.TempSnapshot temps = st.temps;
        int f1 = st.fan1;
        int f2 = st.fan2;
        int mode = st.jmgoMode;
        boolean connected = st.connected;

        if ((!serviceActive || !temps.valid) && previewBridge != null && previewBridge.isConnected()) {
            connected = true;
            temps = previewBridge.readTemperatures();
            int[] d = previewBridge.readFanDuty();
            if (d != null && d.length >= 2) {
                f1 = d[0];
                f2 = d[1];
            }
            mode = previewBridge.readFanMode();
        }

        if (connected) {
            connectionView.setText(Strings.connected(l));
            connectionView.setTextColor(Color.parseColor("#4ADE80"));
        } else {
            String err = (previewBridge != null) ? previewBridge.getLastError() : "";
            connectionView.setText(Strings.notConnected(l, err));
            connectionView.setTextColor(Color.parseColor("#F87171"));
        }

        int fcRem = FanControlService.getFastCoolRemainingSec();
        int delayRem = FanControlService.getStartupDelayRemainingSec();

        if (dialogFastCoolStopBtn != null) {
            if (fcRem > 0) {
                dialogFastCoolStopBtn.setText(Strings.btnFastCoolStop(l, fcRem));
                dialogFastCoolStopBtn.setVisibility(View.VISIBLE);
            } else {
                dialogFastCoolStopBtn.setVisibility(View.GONE);
            }
        }

        if (localTestRunning || FanControlService.isTestActive()) {
            String tName = localTestRunning ? getTestName(l, activeTestTarget) : FanControlService.getActiveTestLabel();
            setBadge(Strings.badgeFanTest(l, tName), "#0284C7");
        } else if (fcRem > 0) {
            setBadge(Strings.badgeFastCool(l, fcRem), "#0284C7");
        } else if (serviceActive && enabledPref) {
            if (delayRem > 0 || st.state == FanControlService.STATE_STARTUP_DELAY) {
                setBadge(Strings.badgeStartupDelay(l, delayRem), "#0369A1");
            } else if (st.state == FanControlService.STATE_SAFETY_HANDOFF) {
                setBadge(Strings.badgeSafetyHandoff(l), "#D97706");
            } else if (st.state == FanControlService.STATE_QUIET_ACTIVE) {
                setBadge(Strings.badgeQuietActive(l, st.message), "#16A34A");
            } else {
                setBadge(Strings.badgeStarting(l), "#0284C7");
            }
        } else {
            setBadge(Strings.badgeStockAuto(l), "#334155");
        }

        if (enabledPref) {
            toggleBtn.setText(Strings.btnDisable(l));
            styleTvButton(toggleBtn, "#B91C1C", "#DC2626");
        } else {
            toggleBtn.setText(Strings.btnEnable(l, curve));
            styleTvButton(toggleBtn, "#15803D", "#16A34A");
        }

        if (temps.valid) {
            laserTempView.setText(String.format(loc, "%.1f °C", temps.maxLaser));
            dmdTempView.setText(String.format(loc, "%.1f °C", temps.dmd));
            detailTempView.setText(Strings.sensorDetails(l, temps));
        } else {
            laserTempView.setText("-- °C");
            dmdTempView.setText("-- °C");
            detailTempView.setText(Strings.sensorPlaceholder(l));
        }

        if (f1 >= 0 && f2 >= 0) {
            fanSpeedView.setText(String.format(loc, "%d%% / %d%%", f1, f2));
        } else {
            fanSpeedView.setText("--% / --%");
        }

        if (mode == JmgoBridge.FAN_MODE_AUTO) {
            modeView.setText(Strings.modeStockAuto(l));
            modeView.setTextColor(Color.parseColor("#93C5FD"));
        } else if (mode == JmgoBridge.FAN_MODE_ECO_MANUAL) {
            modeView.setText(Strings.modeApp(l));
            modeView.setTextColor(Color.parseColor("#4ADE80"));
        } else {
            modeView.setText(Strings.modeUnknown(l, mode));
            modeView.setTextColor(Color.parseColor("#E2E8F0"));
        }

        profileBtn.setText(Strings.btnProfile(l, FanPrefs.getProfile(this)));
        autostartBtn.setText(Strings.btnAutostart(l, FanPrefs.getAutostartDelaySec(this)));
        toolsBtn.setText(Strings.btnTools(l, fcRem));
        if (fcRem > 0) {
            styleTvButton(toolsBtn, "#0369A1", "#0284C7");
        } else {
            styleTvButton(toolsBtn, "#1E293B", "#0284C7");
        }
        applyLanguageButtonLook(langBtn, l, FanPrefs.getLanguage(this));
    }

    // -------------------------------------------------------------------------
    // UI Helpers
    // -------------------------------------------------------------------------

    private Dialog createTvDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        dialog.setCancelable(true);
        return dialog;
    }

    private TextView makeDialogTitle(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#F8FAFC"));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        tv.setLayoutParams(lp);
        return tv;
    }

    private void applyLanguageButtonLook(Button btn, String resolvedLang, String prefLang) {
        btn.setText(Strings.btnLanguage(resolvedLang, prefLang) + "  ▾");
        FlagDrawable flag = new FlagDrawable(resolvedLang, dp(24), dp(16), dp(3));
        flag.setBounds(0, 0, dp(24), dp(16));
        btn.setCompoundDrawables(flag, null, null, null);
        btn.setCompoundDrawablePadding(dp(8));
    }

    private void setBadge(String text, String hexColor) {
        badgeView.setText(text);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(dp(8));
        badgeView.setBackground(bg);
    }

    private LinearLayout makeCard(String hexBg) {
        return makeStyledCard(hexBg, "#1E293B", 1);
    }

    private LinearLayout makeStyledCard(String hexBg, String hexStroke, int strokeDp) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(12), dp(18), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexBg));
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(strokeDp), Color.parseColor(hexStroke));
        card.setBackground(bg);
        return card;
    }

    private TextView[] addMetricTile(LinearLayout parent, String label, String initialVal) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#0F172A"));
        bg.setCornerRadius(dp(10));
        tile.setBackground(bg);

        TextView lbl = new TextView(this);
        lbl.setText(label);
        lbl.setTextColor(Color.parseColor("#94A3B8"));
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tile.addView(lbl);

        TextView val = new TextView(this);
        val.setText(initialVal);
        val.setTextColor(Color.parseColor("#F8FAFC"));
        val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        val.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams vLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        vLp.topMargin = dp(2);
        tile.addView(val, vLp);

        LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tLp.setMargins(dp(4), 0, dp(4), 0);
        parent.addView(tile, tLp);
        return new TextView[]{lbl, val};
    }

    private Button makeTvButton(String text, String normalHex, String focusedHex) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setFocusable(true);
        b.setFocusableInTouchMode(true);
        b.setPadding(dp(10), 0, dp(10), 0);
        styleTvButton(b, normalHex, focusedHex);
        return b;
    }

    private Button makeSmallBtn(String text, String normalHex, String focusedHex) {
        Button b = makeTvButton(text, normalHex, focusedHex);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        b.setPadding(dp(4), 0, dp(4), 0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        return b;
    }

    private void styleTvButton(Button b, String normalHex, String focusedHex) {
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(Color.parseColor(normalHex));
        normal.setCornerRadius(dp(10));
        normal.setStroke(dp(2), Color.parseColor("#334155"));

        GradientDrawable focused = new GradientDrawable();
        focused.setColor(Color.parseColor(focusedHex));
        focused.setCornerRadius(dp(10));
        focused.setStroke(dp(3), Color.parseColor("#38BDF8"));

        StateListDrawable sld = new StateListDrawable();
        sld.addState(new int[]{android.R.attr.state_focused}, focused);
        sld.addState(new int[]{android.R.attr.state_pressed}, focused);
        sld.addState(new int[]{}, normal);
        b.setBackground(sld);
    }

    private void styleDialogOption(View v, boolean selected) {
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(Color.parseColor(selected ? "#162A45" : "#131C31"));
        normal.setCornerRadius(dp(10));
        normal.setStroke(dp(1), Color.parseColor(selected ? "#38BDF8" : "#1E293B"));

        GradientDrawable focused = new GradientDrawable();
        focused.setColor(Color.parseColor("#1E3A5F"));
        focused.setCornerRadius(dp(10));
        focused.setStroke(dp(3), Color.parseColor("#38BDF8"));

        StateListDrawable sld = new StateListDrawable();
        sld.addState(new int[]{android.R.attr.state_focused}, focused);
        sld.addState(new int[]{android.R.attr.state_pressed}, focused);
        sld.addState(new int[]{}, normal);
        v.setBackground(sld);
    }

    private int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private int dp(int v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }
}
