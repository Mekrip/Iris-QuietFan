package org.irisquietfan.app;

import android.content.Context;

import java.util.Locale;

public class Strings {

    public static String resolveLang(Context ctx) {
        String pref = FanPrefs.getLanguage(ctx);
        if (FanPrefs.LANG_DE.equals(pref) || FanPrefs.LANG_FR.equals(pref) || FanPrefs.LANG_EN.equals(pref)) {
            return pref;
        }
        String sys = Locale.getDefault().getLanguage();
        if ("de".equalsIgnoreCase(sys)) return FanPrefs.LANG_DE;
        if ("fr".equalsIgnoreCase(sys)) return FanPrefs.LANG_FR;
        return FanPrefs.LANG_EN;
    }

    public static Locale localeFor(String lang) {
        if (FanPrefs.LANG_DE.equals(lang)) return Locale.GERMAN;
        if (FanPrefs.LANG_FR.equals(lang)) return Locale.FRENCH;
        return Locale.US;
    }

    public static String appTitle(String l) {
        return "Iris QuietFan v1.0";
    }

    public static String connected(String l) {
        if ("de".equals(l)) return "● Verbunden mit Systemdienst";
        if ("fr".equals(l)) return "● Connecté au service système";
        return "● Connected to system service";
    }

    public static String notConnected(String l, String err) {
        String suffix = (err == null || err.isEmpty()) ? "" : " (" + err + ")";
        if ("de".equals(l)) return "○ Nicht verbunden" + suffix;
        if ("fr".equals(l)) return "○ Non connecté" + suffix;
        return "○ Not connected" + suffix;
    }

    public static String connecting(String l) {
        if ("de".equals(l)) return "Verbinde mit Projektor-Dienst...";
        if ("fr".equals(l)) return "Connexion au service du projecteur...";
        return "Connecting to projector service...";
    }

    public static String badgeStockAuto(String l) {
        if ("de".equals(l)) return "ORIGINAL-AUTOMATIK AKTIV (App AUS)";
        if ("fr".equals(l)) return "MODE AUTO D'ORIGINE (App DÉSACTIVÉE)";
        return "STOCK AUTO CONTROL (App OFF)";
    }

    public static String badgeQuietActive(String l, String detail) {
        if ("de".equals(l)) return "LEISER MODUS AKTIV - " + detail;
        if ("fr".equals(l)) return "MODE SILENCIEUX ACTIF - " + detail;
        return "QUIET MODE ACTIVE - " + detail;
    }

    public static String badgeStarting(String l) {
        if ("de".equals(l)) return "STEUERUNG STARTET...";
        if ("fr".equals(l)) return "DÉMARRAGE DU CONTRÔLE...";
        return "STARTING CONTROL...";
    }

    public static String badgeSafetyHandoff(String l) {
        if ("de".equals(l)) return "SICHERHEITS-ÜBERGABE AN ORIGINAL-AUTO";
        if ("fr".equals(l)) return "BASCULE DE SÉCURITÉ VERS AUTO D'ORIGINE";
        return "SAFETY HANDOFF TO STOCK AUTO";
    }

    public static String badgeFanTest(String l, String testName) {
        if ("de".equals(l)) return "LÜFTER-TEST AKTIV: " + testName;
        if ("fr".equals(l)) return "TEST VENTILATEUR ACTIF : " + testName;
        return "FAN TEST ACTIVE: " + testName;
    }

    public static String metricLaserMax(String l) {
        if ("de".equals(l)) return "Laser Max";
        if ("fr".equals(l)) return "Laser Max";
        return "Laser Max";
    }

    public static String metricDmd(String l) {
        if ("de".equals(l)) return "DMD Chip";
        if ("fr".equals(l)) return "Puce DMD";
        return "DMD Chip";
    }

    public static String metricFans(String l) {
        if ("de".equals(l)) return "Lüfter 1 / 2";
        if ("fr".equals(l)) return "Ventil. 1 / 2";
        return "Fan 1 / 2";
    }

    public static String metricController(String l) {
        if ("de".equals(l)) return "Aktive Regelung";
        if ("fr".equals(l)) return "Contrôle actif";
        return "Active Control";
    }

    public static String modeStockAuto(String l) {
        if ("de".equals(l)) return "Original Auto/PID";
        if ("fr".equals(l)) return "Auto/PID d'origine";
        return "Stock Auto/PID";
    }

    public static String modeApp(String l) {
        return "QuietFan App";
    }

    public static String modeUnknown(String l, int mode) {
        if ("de".equals(l)) return "Modus " + mode;
        if ("fr".equals(l)) return "Mode " + mode;
        return "Mode " + mode;
    }

    public static String sensorDetails(String l, JmgoBridge.TempSnapshot t) {
        Locale loc = localeFor(l);
        String prefix = "de".equals(l) ? "Sensoren:" : ("fr".equals(l) ? "Capteurs :" : "Sensors:");
        String camLbl = "de".equals(l) ? "Kamera" : ("fr".equals(l) ? "Caméra" : "Camera");
        StringBuilder sb = new StringBuilder();
        sb.append(prefix).append("   ")
          .append(String.format(loc, "L1: %.1f °C   |   L2: %.1f °C   |   L3: %.1f °C", t.laser1, t.laser2, t.laser3));
        if (t.hasLaser4) {
            sb.append(String.format(loc, "   |   L4: %.1f °C", t.laser4));
        }
        if (t.hasCamera) {
            sb.append(String.format(loc, "   |   %s: %.1f °C", camLbl, t.camera));
        }
        return sb.toString();
    }

    public static String sensorPlaceholder(String l) {
        if ("de".equals(l)) return "Sensoren: warte auf Temperaturdaten...";
        if ("fr".equals(l)) return "Capteurs : en attente des températures...";
        return "Sensors: waiting for temperature readings...";
    }

    public static String btnEnable(String l) {
        if ("de".equals(l)) return "Leise Lüftersteuerung AKTIVIEREN";
        if ("fr".equals(l)) return "ACTIVER le mode ventilateur silencieux";
        return "ENABLE Quiet Fan Control";
    }

    public static String btnDisable(String l) {
        if ("de".equals(l)) return "AUSSCHALTEN & komplett an Original-Automatik übergeben";
        if ("fr".equals(l)) return "DÉSACTIVER & rendre le contrôle au système d'origine";
        return "DISABLE & hand full control back to stock Auto/PID";
    }

    public static String btnProfile(String l, int profile) {
        if ("de".equals(l)) {
            return profile == FanPrefs.PROFILE_BALANCED
                    ? "Profil: Ausgewogen (24% / 29%)"
                    : "Profil: Leise (20% / 25%)";
        }
        if ("fr".equals(l)) {
            return profile == FanPrefs.PROFILE_BALANCED
                    ? "Profil : Équilibré (24% / 29%)"
                    : "Profil : Silencieux (20% / 25%)";
        }
        return profile == FanPrefs.PROFILE_BALANCED
                ? "Profile: Balanced (24% / 29%)"
                : "Profile: Quiet (20% / 25%)";
    }

    public static String btnAutostart(String l, boolean on) {
        if ("de".equals(l)) return "Autostart nach Neustart: " + (on ? "EIN" : "AUS");
        if ("fr".equals(l)) return "Démarrage auto : " + (on ? "OUI" : "NON");
        return "Start on boot: " + (on ? "ON" : "OFF");
    }

    public static String btnLanguage(String l, String prefLang) {
        String val;
        if (FanPrefs.LANG_AUTO.equals(prefLang)) {
            String resolvedName = "de".equals(l) ? "DE" : ("fr".equals(l) ? "FR" : "EN");
            if ("de".equals(l)) val = "System (" + resolvedName + ")";
            else if ("fr".equals(l)) val = "Système (" + resolvedName + ")";
            else val = "Auto (" + resolvedName + ")";
        } else if (FanPrefs.LANG_DE.equals(prefLang)) {
            val = "Deutsch";
        } else if (FanPrefs.LANG_FR.equals(prefLang)) {
            val = "Français";
        } else {
            val = "English";
        }
        if ("de".equals(l)) return "Sprache: " + val;
        if ("fr".equals(l)) return "Langue : " + val;
        return "Language: " + val;
    }

    public static String testHeaderIdle(String l) {
        if ("de".equals(l)) return "Einzel-Lüftertest (dreht gewählten Lüfter 5 Sek. auf 75 %, danach automatisch zurück):";
        if ("fr".equals(l)) return "Test individuel des ventilateurs (75 % pendant 5 s, puis retour automatique) :";
        return "Individual fan test (spins selected fan to 75% for 5 sec, then restores automatically):";
    }

    public static String testHeaderRunning(String l, String name, int sec) {
        Locale loc = localeFor(l);
        if ("de".equals(l)) return String.format(loc, "TEST LÄUFT: %s - noch %d Sek. (danach automatisch zurück)...", name, sec);
        if ("fr".equals(l)) return String.format(loc, "TEST EN COURS : %s - %d s restantes (retour auto)...", name, sec);
        return String.format(loc, "TESTING: %s - %d sec remaining (auto-restoring)...", name, sec);
    }

    public static String testUnavailable(String l) {
        if ("de".equals(l)) return "Lüftertest nicht möglich - keine Verbindung zum Systemdienst.";
        if ("fr".equals(l)) return "Test impossible - non connecté au service système.";
        return "Fan test unavailable - not connected to system service.";
    }

    public static String btnTestFan1(String l) {
        if ("de".equals(l)) return "Lüfter 1 testen (75%)";
        if ("fr".equals(l)) return "Tester Ventil. 1 (75%)";
        return "Test Fan 1 (75%)";
    }

    public static String btnTestFan2(String l) {
        if ("de".equals(l)) return "Lüfter 2 testen (75%)";
        if ("fr".equals(l)) return "Tester Ventil. 2 (75%)";
        return "Test Fan 2 (75%)";
    }

    public static String btnTestBoth(String l) {
        if ("de".equals(l)) return "Beide testen (75%)";
        if ("fr".equals(l)) return "Tester les deux (75%)";
        return "Test Both (75%)";
    }

    public static String testNameFan1(String l) {
        if ("de".equals(l)) return "Lüfter 1 (75% / 25%)";
        if ("fr".equals(l)) return "Ventil. 1 (75% / 25%)";
        return "Fan 1 (75% / 25%)";
    }

    public static String testNameFan2(String l) {
        if ("de".equals(l)) return "Lüfter 2 (20% / 75%)";
        if ("fr".equals(l)) return "Ventil. 2 (20% / 75%)";
        return "Fan 2 (20% / 75%)";
    }

    public static String testNameBoth(String l) {
        if ("de".equals(l)) return "Beide Lüfter (75% / 75%)";
        if ("fr".equals(l)) return "Deux ventil. (75% / 75%)";
        return "Both Fans (75% / 75%)";
    }

    public static String safetyFooter(String l) {
        if ("de".equals(l)) {
            return "Sicherheitskurve (1,5 °C Hysterese):   < 44,0 °C → Leise (20/25 %)   |   " +
                    "44,0-46,5 °C → 25/30 %   |   46,5-49,0 °C → 30/35 %   |   " +
                    "≥ 49,0 °C Laser, ≥ 60 °C DMD, Standby oder Fehler → sofortige Übergabe an Original Auto/PID (57 °C Not-Aus immer aktiv).";
        }
        if ("fr".equals(l)) {
            return "Courbe de sécurité (hystérésis 1,5 °C) :   < 44,0 °C → Silencieux (20/25 %)   |   " +
                    "44,0-46,5 °C → 25/30 %   |   46,5-49,0 °C → 30/35 %   |   " +
                    "≥ 49,0 °C laser, ≥ 60 °C DMD, veille ou erreur → bascule immédiate vers Auto/PID d'origine (coupure 57 °C toujours active).";
        }
        return "Safety curve (1.5 °C hysteresis):   < 44.0 °C → Quiet (20/25%)   |   " +
                "44.0-46.5 °C → 25/30%   |   46.5-49.0 °C → 30/35%   |   " +
                "≥ 49.0 °C laser, ≥ 60 °C DMD, standby or error → immediate handoff to stock Auto/PID (57 °C factory cutoff always active).";
    }

    public static String svcStatusActive(String l, int tier, int f1, int f2, double maxLaser) {
        Locale loc = localeFor(l);
        if ("de".equals(l)) {
            String tn = tier == 0 ? "Leise" : (tier == 1 ? "Stufe 1" : "Stufe 2");
            return String.format(loc, "%s: %d%% / %d%% (Laser %.1f °C)", tn, f1, f2, maxLaser);
        }
        if ("fr".equals(l)) {
            String tn = tier == 0 ? "Silencieux" : (tier == 1 ? "Palier 1" : "Palier 2");
            return String.format(loc, "%s : %d%% / %d%% (Laser %.1f °C)", tn, f1, f2, maxLaser);
        }
        String tn = tier == 0 ? "Quiet" : (tier == 1 ? "Step 1" : "Step 2");
        return String.format(loc, "%s: %d%% / %d%% (Laser %.1f °C)", tn, f1, f2, maxLaser);
    }

    public static String svcStatusWarmHandoff(String l, double maxLaser, double dmd) {
        Locale loc = localeFor(l);
        if ("de".equals(l)) return String.format(loc, "Warm (Laser %.1f °C / DMD %.1f °C) - Original Auto aktiv", maxLaser, dmd);
        if ("fr".equals(l)) return String.format(loc, "Chaud (Laser %.1f °C / DMD %.1f °C) - Auto d'origine actif", maxLaser, dmd);
        return String.format(loc, "Warm (Laser %.1f °C / DMD %.1f °C) - Stock Auto active", maxLaser, dmd);
    }

    public static String svcStatusStandby(String l) {
        if ("de".equals(l)) return "Standby: an Original-Automatik übergeben";
        if ("fr".equals(l)) return "Veille : contrôle rendu au mode Auto d'origine";
        return "Standby: handed back to stock Auto";
    }

    public static String svcStatusSensorError(String l) {
        if ("de".equals(l)) return "Sensor-Lesefehler - Original Auto aktiv";
        if ("fr".equals(l)) return "Erreur capteur - Auto d'origine actif";
        return "Sensor read error - Stock Auto active";
    }

    public static String svcStatusControlError(String l) {
        if ("de".equals(l)) return "Steuerungsfehler - Original Auto aktiv";
        if ("fr".equals(l)) return "Erreur de contrôle - Auto d'origine actif";
        return "Control error - Stock Auto active";
    }

    public static String notifChannelName(String l) {
        if ("de".equals(l)) return "Iris QuietFan Steuerung";
        if ("fr".equals(l)) return "Contrôle Iris QuietFan";
        return "Iris QuietFan Control";
    }

    public static String notifChannelDesc(String l) {
        if ("de".equals(l)) return "Temperaturüberwachte Lüftersteuerung";
        if ("fr".equals(l)) return "Régulation thermique des ventilateurs";
        return "Temperature-monitored projector fan control";
    }
}
