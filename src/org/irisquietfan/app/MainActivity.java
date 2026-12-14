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
    private String appVersion = "1.1.0";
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
    private TextView testStatusView;
    private TextView footerView;

    private Button toggleBtn;
    private Button autostartBtn;
    private Button langBtn;
    private Button checkUpdateBtn;
    private Button testFan1Btn;
    private Button testFan2Btn;
    private Button testBothBtn;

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
                updateTestStatusText(Strings.resolveLang(MainActivity.this));
                uiHandler.postDelayed(this, 1000L);
            }
        }
    };

    private final Runnable refreshTask = new Runnable() {
        @Override
        public void run() {
            if (!mainUiBuilt) return;
            refreshUi();
            uiHandler.postDelayed(this, 1500L);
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
        return "1.1.0";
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
        outer.setPadding(dp(56), dp(28), dp(56), dp(28));
        scroll.addView(outer);

        LinearLayout card = makeStyledCard("#131C31", "#F59E0B", 2);
        card.setPadding(dp(28), dp(24), dp(28), dp(24));
        outer.addView(card, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // Top row: App title + Language switch
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(topRow, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        discTitleView = new TextView(this);
        discTitleView.setText(Strings.disclaimerTitle(l));
        discTitleView.setTextColor(Color.parseColor("#FBBF24"));
        discTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        discTitleView.setTypeface(Typeface.DEFAULT_BOLD);
        topRow.addView(discTitleView, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        discLangBtn = makeTvButton(Strings.btnLanguage(l, FanPrefs.getLanguage(this)), "#1E293B", "#334155");
        discLangBtn.setPadding(dp(14), 0, dp(14), 0);
        applyLanguageButtonLook(discLangBtn, l, FanPrefs.getLanguage(this));
        discLangBtn.setOnClickListener(v -> showLanguageDialog(true));
        LinearLayout.LayoutParams langLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(42));
        langLp.leftMargin = dp(16);
        topRow.addView(discLangBtn, langLp);

        discBodyView = new TextView(this);
        discBodyView.setText(Strings.disclaimerBody(l));
        discBodyView.setTextColor(Color.parseColor("#E2E8F0"));
        discBodyView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        discBodyView.setLineSpacing(dp(4), 1.0f);
        LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        bodyLp.topMargin = dp(18);
        card.addView(discBodyView, bodyLp);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = dp(24);
        card.addView(btnRow, rowLp);

        discAcceptBtn = makeTvButton(Strings.disclaimerAccept(l), "#15803D", "#16A34A");
        discAcceptBtn.setOnClickListener(v -> {
            FanPrefs.setDisclaimerAccepted(this);
            enterMainScreen();
        });
        LinearLayout.LayoutParams accLp = new LinearLayout.LayoutParams(0, dp(52), 1.3f);
        accLp.rightMargin = dp(10);
        btnRow.addView(discAcceptBtn, accLp);

        discDeclineBtn = makeTvButton(Strings.disclaimerDecline(l), "#7F1D1D", "#B91C1C");
        discDeclineBtn.setOnClickListener(v -> finish());
        LinearLayout.LayoutParams decLp = new LinearLayout.LayoutParams(0, dp(52), 1f);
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
    // Main Screen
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

        // Silent background checks on startup
        checkUpdates(false);
        loadAnnouncement();
    }

    private void buildMainUi() {
        String l = Strings.resolveLang(this);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#0B1120"));
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(44), dp(22), dp(44), dp(22));
        scroll.addView(root);

        // Header Row
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        titleView = new TextView(this);
        titleView.setText(Strings.appTitle(l, appVersion));
        titleView.setTextColor(Color.parseColor("#F8FAFC"));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 27);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(titleView, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        connectionView = new TextView(this);
        connectionView.setText(Strings.connecting(l));
        connectionView.setTextColor(Color.parseColor("#94A3B8"));
        connectionView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        header.addView(connectionView);
        root.addView(header);

        // Remote Announcement Banner (hidden until an active non-dismissed message is loaded)
        announcementCard = makeStyledCard("#0F243E", "#38BDF8", 2);
        announcementCard.setOrientation(LinearLayout.HORIZONTAL);
        announcementCard.setGravity(Gravity.CENTER_VERTICAL);
        announcementCard.setVisibility(View.GONE);
        LinearLayout.LayoutParams annLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        annLp.topMargin = dp(12);
        root.addView(announcementCard, annLp);

        LinearLayout annTextCol = new LinearLayout(this);
        annTextCol.setOrientation(LinearLayout.VERTICAL);
        announcementCard.addView(annTextCol, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        announcementTitleView = new TextView(this);
        announcementTitleView.setTextColor(Color.parseColor("#38BDF8"));
        announcementTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        announcementTitleView.setTypeface(Typeface.DEFAULT_BOLD);
        annTextCol.addView(announcementTitleView);

        announcementBodyView = new TextView(this);
        announcementBodyView.setTextColor(Color.parseColor("#E2E8F0"));
        announcementBodyView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        LinearLayout.LayoutParams abLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        abLp.topMargin = dp(3);
        annTextCol.addView(announcementBodyView, abLp);

        announcementDismissBtn = makeTvButton(Strings.btnDismissAnnouncement(l), "#1E293B", "#334155");
        announcementDismissBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        announcementDismissBtn.setPadding(dp(14), 0, dp(14), 0);
        announcementDismissBtn.setOnClickListener(v -> onDismissAnnouncementClicked());
        LinearLayout.LayoutParams adLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(40));
        adLp.leftMargin = dp(14);
        announcementCard.addView(announcementDismissBtn, adLp);

        // Update Available Banner Button (hidden unless newer release found)
        updateBannerBtn = makeTvButton("", "#1D4ED8", "#2563EB");
        updateBannerBtn.setVisibility(View.GONE);
        updateBannerBtn.setOnClickListener(v -> onUpdateBannerClicked());
        LinearLayout.LayoutParams ubLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(48));
        ubLp.topMargin = dp(12);
        root.addView(updateBannerBtn, ubLp);

        updateNoteView = new TextView(this);
        updateNoteView.setVisibility(View.GONE);
        updateNoteView.setTextColor(Color.parseColor("#FBBF24"));
        updateNoteView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        LinearLayout.LayoutParams unLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        unLp.topMargin = dp(6);
        root.addView(updateNoteView, unLp);

        // Status Card
        LinearLayout statusCard = makeCard("#131C31");
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = dp(12);
        root.addView(statusCard, cardLp);

        badgeView = new TextView(this);
        badgeView.setTextColor(Color.WHITE);
        badgeView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        badgeView.setTypeface(Typeface.DEFAULT_BOLD);
        badgeView.setPadding(dp(16), dp(8), dp(16), dp(8));
        statusCard.addView(badgeView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // Metrics Grid (4 columns)
        LinearLayout metricsRow = new LinearLayout(this);
        metricsRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        mLp.topMargin = dp(12);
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
        detailTempView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dLp.topMargin = dp(10);
        statusCard.addView(detailTempView, dLp);

        // Controls Card
        LinearLayout controlsCard = makeCard("#131C31");
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cLp.topMargin = dp(12);
        root.addView(controlsCard, cLp);

        toggleBtn = makeTvButton(Strings.btnEnable(l), "#15803D", "#16A34A");
        toggleBtn.setOnClickListener(v -> onToggleClicked());
        controlsCard.addView(toggleBtn, buttonLp(0));

        LinearLayout subRow = new LinearLayout(this);
        subRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        sLp.topMargin = dp(10);
        controlsCard.addView(subRow, sLp);

        autostartBtn = makeTvButton(Strings.btnAutostart(l, FanPrefs.isAutostart(this)), "#1E293B", "#334155");
        autostartBtn.setOnClickListener(v -> onAutostartClicked());
        LinearLayout.LayoutParams aLp = new LinearLayout.LayoutParams(0, dp(48), 1.05f);
        aLp.rightMargin = dp(8);
        subRow.addView(autostartBtn, aLp);

        langBtn = makeTvButton(Strings.btnLanguage(l, FanPrefs.getLanguage(this)), "#1E293B", "#334155");
        langBtn.setPadding(dp(14), 0, dp(14), 0);
        applyLanguageButtonLook(langBtn, l, FanPrefs.getLanguage(this));
        langBtn.setOnClickListener(v -> showLanguageDialog(false));
        LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(0, dp(48), 0.95f);
        lLp.leftMargin = dp(4);
        lLp.rightMargin = dp(4);
        subRow.addView(langBtn, lLp);

        checkUpdateBtn = makeTvButton(Strings.btnCheckUpdate(l, false, null), "#1E293B", "#334155");
        checkUpdateBtn.setOnClickListener(v -> onCheckUpdateClicked());
        LinearLayout.LayoutParams uLp = new LinearLayout.LayoutParams(0, dp(48), 1.0f);
        uLp.leftMargin = dp(8);
        subRow.addView(checkUpdateBtn, uLp);

        // Fan Test Card
        LinearLayout testCard = makeCard("#131C31");
        LinearLayout.LayoutParams tcLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        tcLp.topMargin = dp(12);
        root.addView(testCard, tcLp);

        testStatusView = new TextView(this);
        testStatusView.setText(Strings.testHeaderIdle(l));
        testStatusView.setTextColor(Color.parseColor("#CBD5E1"));
        testStatusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        testCard.addView(testStatusView);

        LinearLayout testRow = new LinearLayout(this);
        testRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        trLp.topMargin = dp(10);
        testCard.addView(testRow, trLp);

        testFan1Btn = makeTvButton(Strings.btnTestFan1(l), "#1E293B", "#0284C7");
        testFan1Btn.setOnClickListener(v -> startFanTest(1, 75, 25, 5));
        LinearLayout.LayoutParams t1Lp = new LinearLayout.LayoutParams(0, dp(46), 1f);
        t1Lp.rightMargin = dp(8);
        testRow.addView(testFan1Btn, t1Lp);

        testFan2Btn = makeTvButton(Strings.btnTestFan2(l), "#1E293B", "#0284C7");
        testFan2Btn.setOnClickListener(v -> startFanTest(2, 20, 75, 5));
        LinearLayout.LayoutParams t2Lp = new LinearLayout.LayoutParams(0, dp(46), 1f);
        t2Lp.leftMargin = dp(4);
        t2Lp.rightMargin = dp(4);
        testRow.addView(testFan2Btn, t2Lp);

        testBothBtn = makeTvButton(Strings.btnTestBoth(l), "#1E293B", "#0284C7");
        testBothBtn.setOnClickListener(v -> startFanTest(3, 75, 75, 5));
        LinearLayout.LayoutParams t3Lp = new LinearLayout.LayoutParams(0, dp(46), 1f);
        t3Lp.leftMargin = dp(8);
        testRow.addView(testBothBtn, t3Lp);

        // Safety Info Footer
        footerView = new TextView(this);
        footerView.setText(Strings.safetyFooter(l));
        footerView.setTextColor(Color.parseColor("#64748B"));
        footerView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        fLp.topMargin = dp(12);
        root.addView(footerView, fLp);

        setContentView(scroll);
        toggleBtn.requestFocus();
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
        if (toggleBtn != null) {
            toggleBtn.requestFocus();
        }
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
        if (mainUiBuilt) {
            refreshUpdateViews(Strings.resolveLang(this));
        }

        GitHubClient.checkLatestRelease(appVersion, info -> uiHandler.post(() -> {
            checkingUpdates = false;
            if (!mainUiBuilt) return;

            if (info.error != null) {
                if (manual) {
                    lastUpdateError = info.error;
                }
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
                    if (mainUiBuilt) {
                        refreshUpdateViews(Strings.resolveLang(MainActivity.this));
                    }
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
    // Fan Controls & Test Actions
    // -------------------------------------------------------------------------

    private void onToggleClicked() {
        if (localTestRunning) {
            uiHandler.removeCallbacks(testCountdownTask);
            localTestRunning = false;
            FanControlService.endTestPause();
            updateTestStatusText(Strings.resolveLang(this));
        }
        boolean currentlyEnabled = FanPrefs.isEnabled(this) || FanControlService.isRunning;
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

    private void onAutostartClicked() {
        boolean next = !FanPrefs.isAutostart(this);
        FanPrefs.setAutostart(this, next);
        refreshUi();
    }

    private void showLanguageDialog(boolean isDisclaimer) {
        String l = Strings.resolveLang(this);
        String currentPref = FanPrefs.getLanguage(this);

        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        ScrollView scroll = new ScrollView(this);
        LinearLayout card = makeStyledCard("#0F172A", "#38BDF8", 2);
        card.setPadding(dp(22), dp(18), dp(22), dp(18));
        scroll.addView(card, new LinearLayout.LayoutParams(dp(440), LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView header = new TextView(this);
        header.setText(Strings.langDialogTitle(l));
        header.setTextColor(Color.parseColor("#F8FAFC"));
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        hLp.bottomMargin = dp(12);
        card.addView(header, hLp);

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
            row.setPadding(dp(14), dp(10), dp(14), dp(10));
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
            nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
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
                    if (FanControlService.isRunning) {
                        FanControlService.start(this);
                    }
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
        dialog.setCancelable(true);
        dialog.show();
        if (focusTarget != null) {
            focusTarget.requestFocus();
        }
    }

    private void applyLanguageButtonLook(Button btn, String resolvedLang, String prefLang) {
        btn.setText(Strings.btnLanguage(resolvedLang, prefLang) + "  ▾");
        FlagDrawable flag = new FlagDrawable(resolvedLang, dp(26), dp(17), dp(3));
        flag.setBounds(0, 0, dp(26), dp(17));
        btn.setCompoundDrawables(flag, null, null, null);
        btn.setCompoundDrawablePadding(dp(8));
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

    private void startFanTest(int target, int fan1, int fan2, int seconds) {
        String l = Strings.resolveLang(this);
        if (previewBridge == null || !previewBridge.isConnected()) {
            testStatusView.setText(Strings.testUnavailable(l));
            testStatusView.setTextColor(Color.parseColor("#F87171"));
            return;
        }
        uiHandler.removeCallbacks(testCountdownTask);
        localTestRunning = true;
        activeTestTarget = target;
        testRemainingSec = seconds;

        String name = getTestName(l, target);
        FanControlService.beginTestPause((seconds + 1) * 1000L, name);
        previewBridge.setCustomFanDuty(fan1, fan2);

        updateTestStatusText(l);
        refreshUi();
        uiHandler.postDelayed(testCountdownTask, 1000L);
    }

    private void finishFanTest() {
        uiHandler.removeCallbacks(testCountdownTask);
        localTestRunning = false;
        activeTestTarget = 0;
        FanControlService.endTestPause();
        if (FanControlService.isRunning) {
            FanControlService.start(this);
        } else if (previewBridge != null && previewBridge.isConnected()) {
            previewBridge.restoreJmgoAuto();
        }
        if (mainUiBuilt) {
            updateTestStatusText(Strings.resolveLang(this));
            uiHandler.postDelayed(this::refreshUi, 300L);
        }
    }

    private String getTestName(String l, int target) {
        if (target == 1) return Strings.testNameFan1(l);
        if (target == 2) return Strings.testNameFan2(l);
        return Strings.testNameBoth(l);
    }

    private void updateTestStatusText(String l) {
        if (testStatusView == null) return;
        if (localTestRunning) {
            testStatusView.setText(Strings.testHeaderRunning(l, getTestName(l, activeTestTarget), testRemainingSec));
            testStatusView.setTextColor(Color.parseColor("#38BDF8"));
        } else {
            testStatusView.setText(Strings.testHeaderIdle(l));
            testStatusView.setTextColor(Color.parseColor("#CBD5E1"));
        }
    }

    private void refreshUi() {
        if (!mainUiBuilt) return;
        String l = Strings.resolveLang(this);
        Locale loc = Strings.localeFor(l);

        // Update all localized labels live
        titleView.setText(Strings.appTitle(l, appVersion));
        laserLabelView.setText(Strings.metricLaserMax(l));
        dmdLabelView.setText(Strings.metricDmd(l));
        fanLabelView.setText(Strings.metricFans(l));
        modeLabelView.setText(Strings.metricController(l));
        testFan1Btn.setText(Strings.btnTestFan1(l));
        testFan2Btn.setText(Strings.btnTestFan2(l));
        testBothBtn.setText(Strings.btnTestBoth(l));
        footerView.setText(Strings.safetyFooter(l));
        updateTestStatusText(l);
        refreshAnnouncementView(l);
        refreshUpdateViews(l);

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

        if (localTestRunning || FanControlService.isTestActive()) {
            String tName = localTestRunning ? getTestName(l, activeTestTarget) : FanControlService.getActiveTestLabel();
            setBadge(Strings.badgeFanTest(l, tName), "#0284C7");
            if (serviceActive) {
                toggleBtn.setText(Strings.btnDisable(l));
                styleTvButton(toggleBtn, "#B91C1C", "#DC2626");
            } else {
                toggleBtn.setText(Strings.btnEnable(l));
                styleTvButton(toggleBtn, "#15803D", "#16A34A");
            }
        } else if (serviceActive) {
            if (st.state == FanControlService.STATE_SAFETY_HANDOFF) {
                setBadge(Strings.badgeSafetyHandoff(l), "#D97706");
            } else if (st.state == FanControlService.STATE_QUIET_ACTIVE) {
                setBadge(Strings.badgeQuietActive(l, st.message), "#16A34A");
            } else {
                setBadge(Strings.badgeStarting(l), "#0284C7");
            }
            toggleBtn.setText(Strings.btnDisable(l));
            styleTvButton(toggleBtn, "#B91C1C", "#DC2626");
        } else {
            setBadge(Strings.badgeStockAuto(l), "#334155");
            toggleBtn.setText(Strings.btnEnable(l));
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

        autostartBtn.setText(Strings.btnAutostart(l, FanPrefs.isAutostart(this)));
        applyLanguageButtonLook(langBtn, l, FanPrefs.getLanguage(this));
    }

    // -------------------------------------------------------------------------
    // UI Helpers
    // -------------------------------------------------------------------------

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
        card.setPadding(dp(20), dp(14), dp(20), dp(14));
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
        tile.setPadding(dp(14), dp(10), dp(14), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#0F172A"));
        bg.setCornerRadius(dp(10));
        tile.setBackground(bg);

        TextView lbl = new TextView(this);
        lbl.setText(label);
        lbl.setTextColor(Color.parseColor("#94A3B8"));
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tile.addView(lbl);

        TextView val = new TextView(this);
        val.setText(initialVal);
        val.setTextColor(Color.parseColor("#F8FAFC"));
        val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        val.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams vLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        vLp.topMargin = dp(4);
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
        styleTvButton(b, normalHex, focusedHex);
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

    private LinearLayout.LayoutParams buttonLp(int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(54));
        lp.topMargin = dp(topDp);
        return lp;
    }

    private int dp(int v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }
}
