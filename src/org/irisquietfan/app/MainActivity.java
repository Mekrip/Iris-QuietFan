package org.irisquietfan.app;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

public class MainActivity extends Activity {

    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private JmgoBridge previewBridge;

    private TextView badgeView;
    private TextView connectionView;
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
    private Button profileBtn;
    private Button autostartBtn;
    private Button langBtn;
    private Button testFan1Btn;
    private Button testFan2Btn;
    private Button testBothBtn;

    private boolean localTestRunning = false;
    private int testRemainingSec = 0;
    private int activeTestTarget = 0; // 1=fan1, 2=fan2, 3=both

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
            refreshUi();
            uiHandler.postDelayed(this, 1500L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        previewBridge = new JmgoBridge(this, (connected, err) -> uiHandler.post(this::refreshUi));
        previewBridge.connect();

        buildUi();

        if (FanPrefs.isEnabled(this) && !FanControlService.isRunning) {
            FanControlService.start(this);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (previewBridge != null && !previewBridge.isConnected()) {
            previewBridge.connect();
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
        if (localTestRunning) {
            finishFanTest();
        }
        if (previewBridge != null) {
            previewBridge.disconnect();
        }
        super.onDestroy();
    }

    private void buildUi() {
        String l = Strings.resolveLang(this);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#0B1120"));
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(44), dp(24), dp(44), dp(24));
        scroll.addView(root);

        // Header Row
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText(Strings.appTitle(l));
        title.setTextColor(Color.parseColor("#F8FAFC"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        connectionView = new TextView(this);
        connectionView.setText(Strings.connecting(l));
        connectionView.setTextColor(Color.parseColor("#94A3B8"));
        connectionView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        header.addView(connectionView);
        root.addView(header);

        // Status Card
        LinearLayout statusCard = makeCard("#131C31");
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = dp(14);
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
        mLp.topMargin = dp(14);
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
        cLp.topMargin = dp(14);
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

        profileBtn = makeTvButton(Strings.btnProfile(l, FanPrefs.getProfile(this)), "#1E293B", "#334155");
        profileBtn.setOnClickListener(v -> onProfileClicked());
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(0, dp(48), 1.15f);
        pLp.rightMargin = dp(8);
        subRow.addView(profileBtn, pLp);

        autostartBtn = makeTvButton(Strings.btnAutostart(l, FanPrefs.isAutostart(this)), "#1E293B", "#334155");
        autostartBtn.setOnClickListener(v -> onAutostartClicked());
        LinearLayout.LayoutParams aLp = new LinearLayout.LayoutParams(0, dp(48), 1f);
        aLp.leftMargin = dp(4);
        aLp.rightMargin = dp(4);
        subRow.addView(autostartBtn, aLp);

        langBtn = makeTvButton(Strings.btnLanguage(l, FanPrefs.getLanguage(this)), "#1E293B", "#334155");
        langBtn.setOnClickListener(v -> onLanguageClicked());
        LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(0, dp(48), 0.9f);
        lLp.leftMargin = dp(8);
        subRow.addView(langBtn, lLp);

        // Fan Test Card
        LinearLayout testCard = makeCard("#131C31");
        LinearLayout.LayoutParams tcLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        tcLp.topMargin = dp(14);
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

    private void onProfileClicked() {
        int cur = FanPrefs.getProfile(this);
        int next = (cur == FanPrefs.PROFILE_QUIET)
                ? FanPrefs.PROFILE_BALANCED
                : FanPrefs.PROFILE_QUIET;
        FanPrefs.setProfile(this, next);
        if (FanControlService.isRunning) {
            FanControlService.start(this);
        }
        refreshUi();
    }

    private void onAutostartClicked() {
        boolean next = !FanPrefs.isAutostart(this);
        FanPrefs.setAutostart(this, next);
        refreshUi();
    }

    private void onLanguageClicked() {
        String cur = FanPrefs.getLanguage(this);
        String next = FanPrefs.nextLanguage(cur);
        FanPrefs.setLanguage(this, next);
        if (FanControlService.isRunning) {
            FanControlService.start(this); // refresh localized service status/notification
        }
        refreshUi();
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
        updateTestStatusText(Strings.resolveLang(this));
        uiHandler.postDelayed(this::refreshUi, 300L);
    }

    private String getTestName(String l, int target) {
        if (target == 1) return Strings.testNameFan1(l);
        if (target == 2) return Strings.testNameFan2(l);
        return Strings.testNameBoth(l);
    }

    private void updateTestStatusText(String l) {
        if (localTestRunning) {
            testStatusView.setText(Strings.testHeaderRunning(l, getTestName(l, activeTestTarget), testRemainingSec));
            testStatusView.setTextColor(Color.parseColor("#38BDF8"));
        } else {
            testStatusView.setText(Strings.testHeaderIdle(l));
            testStatusView.setTextColor(Color.parseColor("#CBD5E1"));
        }
    }

    private void refreshUi() {
        String l = Strings.resolveLang(this);
        Locale loc = Strings.localeFor(l);

        // Update all localized labels live
        laserLabelView.setText(Strings.metricLaserMax(l));
        dmdLabelView.setText(Strings.metricDmd(l));
        fanLabelView.setText(Strings.metricFans(l));
        modeLabelView.setText(Strings.metricController(l));
        testFan1Btn.setText(Strings.btnTestFan1(l));
        testFan2Btn.setText(Strings.btnTestFan2(l));
        testBothBtn.setText(Strings.btnTestBoth(l));
        footerView.setText(Strings.safetyFooter(l));
        updateTestStatusText(l);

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

        profileBtn.setText(Strings.btnProfile(l, FanPrefs.getProfile(this)));
        autostartBtn.setText(Strings.btnAutostart(l, FanPrefs.isAutostart(this)));
        langBtn.setText(Strings.btnLanguage(l, FanPrefs.getLanguage(this)));
    }

    private void setBadge(String text, String hexColor) {
        badgeView.setText(text);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(dp(8));
        badgeView.setBackground(bg);
    }

    private LinearLayout makeCard(String hexBg) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(20), dp(16), dp(20), dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexBg));
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), Color.parseColor("#1E293B"));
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
