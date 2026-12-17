package org.irisquietfan.app;

import android.content.Context;

import java.util.Locale;

public class Strings {

    public static String resolveLang(Context ctx) {
        String pref = FanPrefs.getLanguage(ctx);
        if (FanPrefs.LANG_DE.equals(pref)
                || FanPrefs.LANG_FR.equals(pref)
                || FanPrefs.LANG_ES.equals(pref)
                || FanPrefs.LANG_TR.equals(pref)
                || FanPrefs.LANG_ZH.equals(pref)
                || FanPrefs.LANG_EN.equals(pref)) {
            return pref;
        }
        String sys = Locale.getDefault().getLanguage();
        if ("de".equalsIgnoreCase(sys)) return FanPrefs.LANG_DE;
        if ("fr".equalsIgnoreCase(sys)) return FanPrefs.LANG_FR;
        if ("es".equalsIgnoreCase(sys)) return FanPrefs.LANG_ES;
        if ("tr".equalsIgnoreCase(sys)) return FanPrefs.LANG_TR;
        if ("zh".equalsIgnoreCase(sys)) return FanPrefs.LANG_ZH;
        return FanPrefs.LANG_EN;
    }

    public static Locale localeFor(String lang) {
        if (FanPrefs.LANG_DE.equals(lang)) return Locale.GERMAN;
        if (FanPrefs.LANG_FR.equals(lang)) return Locale.FRENCH;
        if (FanPrefs.LANG_ES.equals(lang)) return new Locale("es");
        if (FanPrefs.LANG_TR.equals(lang)) return new Locale("tr");
        if (FanPrefs.LANG_ZH.equals(lang)) return Locale.SIMPLIFIED_CHINESE;
        return Locale.US;
    }

    public static String formatMinSec(int totalSec) {
        int s = Math.max(0, totalSec);
        int m = s / 60;
        int r = s % 60;
        return m > 0 ? String.format(Locale.US, "%d:%02d", m, r) : (r + "s");
    }

    public static String appTitle(String l, String ver) {
        return "Iris QuietFan v" + ver;
    }

    public static String connected(String l) {
        if ("de".equals(l)) return "● Verbunden mit Systemdienst";
        if ("fr".equals(l)) return "● Connecté au service système";
        if ("es".equals(l)) return "● Conectado al servicio del sistema";
        if ("tr".equals(l)) return "● Sistem servisine bağlı";
        if ("zh".equals(l)) return "● 已连接系统服务";
        return "● Connected to system service";
    }

    public static String notConnected(String l, String err) {
        String suffix = (err == null || err.isEmpty()) ? "" : " (" + err + ")";
        if ("de".equals(l)) return "○ Nicht verbunden" + suffix;
        if ("fr".equals(l)) return "○ Non connecté" + suffix;
        if ("es".equals(l)) return "○ No conectado" + suffix;
        if ("tr".equals(l)) return "○ Bağlı değil" + suffix;
        if ("zh".equals(l)) return "○ 未连接" + suffix;
        return "○ Not connected" + suffix;
    }

    public static String connecting(String l) {
        if ("de".equals(l)) return "Verbinde mit Projektor-Dienst...";
        if ("fr".equals(l)) return "Connexion au service du projecteur...";
        if ("es".equals(l)) return "Conectando al servicio del proyector...";
        if ("tr".equals(l)) return "Projektör servisine bağlanılıyor...";
        if ("zh".equals(l)) return "正在连接投影仪服务...";
        return "Connecting to projector service...";
    }

    public static String badgeStockAuto(String l) {
        if ("de".equals(l)) return "ORIGINAL-AUTOMATIK AKTIV (App AUS)";
        if ("fr".equals(l)) return "MODE AUTO D'ORIGINE (App DÉSACTIVÉE)";
        if ("es".equals(l)) return "CONTROL AUTO ORIGINAL (App DESACTIVADA)";
        if ("tr".equals(l)) return "ORİJİNAL OTOMATİK KONTROL (Uygulama KAPALI)";
        if ("zh".equals(l)) return "原厂自动温控运行中（应用已关闭）";
        return "STOCK AUTO CONTROL (App OFF)";
    }

    public static String badgeQuietActive(String l, String detail) {
        if ("de".equals(l)) return "LEISER MODUS AKTIV – " + detail;
        if ("fr".equals(l)) return "MODE SILENCIEUX ACTIF – " + detail;
        if ("es".equals(l)) return "MODO SILENCIOSO ACTIVO – " + detail;
        if ("tr".equals(l)) return "SESSİZ MOD AKTİF – " + detail;
        if ("zh".equals(l)) return "静音模式已开启 – " + detail;
        return "QUIET MODE ACTIVE – " + detail;
    }

    public static String badgeStarting(String l) {
        if ("de".equals(l)) return "STEUERUNG STARTET...";
        if ("fr".equals(l)) return "DÉMARRAGE DU CONTRÔLE...";
        if ("es".equals(l)) return "INICIANDO CONTROL...";
        if ("tr".equals(l)) return "KONTROL BAŞLATILIYOR...";
        if ("zh".equals(l)) return "正在启动控制...";
        return "STARTING CONTROL...";
    }

    public static String badgeStartupDelay(String l, int remSec) {
        if ("de".equals(l)) return "EINSCHALT-VERZÖGERUNG: noch " + remSec + " Sek. (Original Auto aktiv)";
        if ("fr".equals(l)) return "DÉLAI AU DÉMARRAGE : " + remSec + " s restantes (Auto d'origine)";
        if ("es".equals(l)) return "RETRASO DE INICIO: " + remSec + " s restantes (Auto original)";
        if ("tr".equals(l)) return "BAŞLANGIÇ GECİKMESİ: " + remSec + " sn. kaldı (Orijinal Auto)";
        if ("zh".equals(l)) return "开机延迟中：剩余 " + remSec + " 秒（原厂自动运行中）";
        return "STARTUP DELAY: " + remSec + "s remaining (Stock Auto active)";
    }

    public static String badgeFastCool(String l, int remSec) {
        String t = formatMinSec(remSec);
        if ("de".equals(l)) return "FAST COOLING AKTIV (90 % / 90 %) – noch " + t;
        if ("fr".equals(l)) return "REFROIDISSEMENT RAPIDE (90 % / 90 %) – " + t;
        if ("es".equals(l)) return "ENFRIAMIENTO RÁPIDO (90 % / 90 %) – " + t;
        if ("tr".equals(l)) return "HIZLI SOĞUTMA AKTİF (90% / 90%) – " + t;
        if ("zh".equals(l)) return "快速降温中 (90% / 90%) – 剩余 " + t;
        return "FAST COOLING ACTIVE (90% / 90%) – " + t + " left";
    }

    public static String badgeSafetyHandoff(String l) {
        if ("de".equals(l)) return "SICHERHEITS-ÜBERGABE AN ORIGINAL-AUTO";
        if ("fr".equals(l)) return "BASCULE DE SÉCURITÉ VERS AUTO D'ORIGINE";
        if ("es".equals(l)) return "TRASPASO DE SEGURIDAD A AUTO ORIGINAL";
        if ("tr".equals(l)) return "GÜVENLİK DEVRETME: ORİJİNAL OTOMATİK";
        if ("zh".equals(l)) return "安全保护：已交回原厂自动控制";
        return "SAFETY HANDOFF TO STOCK AUTO";
    }

    public static String badgeFanTest(String l, String testName) {
        if ("de".equals(l)) return "LÜFTER-TEST AKTIV: " + testName;
        if ("fr".equals(l)) return "TEST VENTILATEUR ACTIF : " + testName;
        if ("es".equals(l)) return "PRUEBA DE VENTILADOR ACTIVA: " + testName;
        if ("tr".equals(l)) return "FAN TESTİ AKTİF: " + testName;
        if ("zh".equals(l)) return "风扇测试中：" + testName;
        return "FAN TEST ACTIVE: " + testName;
    }

    public static String metricLaserMax(String l) {
        if ("es".equals(l)) return "Láser Máx.";
        if ("tr".equals(l)) return "Lazer Maks.";
        if ("zh".equals(l)) return "激光最高温度";
        return "Laser Max";
    }

    public static String metricDmd(String l) {
        if ("fr".equals(l)) return "Puce DMD";
        if ("es".equals(l)) return "Chip DMD";
        if ("tr".equals(l)) return "DMD Çipi";
        if ("zh".equals(l)) return "DMD 芯片";
        return "DMD Chip";
    }

    public static String metricFans(String l) {
        if ("de".equals(l)) return "Lüfter 1 / 2";
        if ("fr".equals(l)) return "Ventil. 1 / 2";
        if ("es".equals(l)) return "Ventil. 1 / 2";
        if ("tr".equals(l)) return "Fan 1 / 2";
        if ("zh".equals(l)) return "风扇 1 / 2";
        return "Fan 1 / 2";
    }

    public static String metricController(String l) {
        if ("de".equals(l)) return "Aktive Regelung";
        if ("fr".equals(l)) return "Contrôle actif";
        if ("es".equals(l)) return "Control activo";
        if ("tr".equals(l)) return "Aktif Kontrol";
        if ("zh".equals(l)) return "当前控制方";
        return "Active Control";
    }

    public static String modeStockAuto(String l) {
        if ("de".equals(l)) return "Original Auto/PID";
        if ("fr".equals(l)) return "Auto/PID d'origine";
        if ("es".equals(l)) return "Auto/PID original";
        if ("tr".equals(l)) return "Orijinal Auto/PID";
        if ("zh".equals(l)) return "原厂自动/PID";
        return "Stock Auto/PID";
    }

    public static String modeStockAutoShort(String l) {
        if ("de".equals(l)) return "Original Auto";
        if ("fr".equals(l)) return "Auto d'origine";
        if ("es".equals(l)) return "Auto original";
        if ("tr".equals(l)) return "Orijinal Auto";
        if ("zh".equals(l)) return "原厂自动";
        return "Stock Auto";
    }

    public static String modeApp(String l) {
        if ("zh".equals(l)) return "QuietFan 应用";
        return "QuietFan App";
    }

    public static String modeUnknown(String l, int mode) {
        if ("de".equals(l)) return "Modus " + mode;
        if ("fr".equals(l)) return "Mode " + mode;
        if ("es".equals(l)) return "Modo " + mode;
        if ("tr".equals(l)) return "Mod " + mode;
        if ("zh".equals(l)) return "模式 " + mode;
        return "Mode " + mode;
    }

    public static String sensorDetails(String l, JmgoBridge.TempSnapshot t) {
        Locale loc = localeFor(l);
        String prefix = "Sensors:";
        String camLbl = "Camera";
        if ("de".equals(l)) { prefix = "Sensoren:"; camLbl = "Kamera"; }
        else if ("fr".equals(l)) { prefix = "Capteurs :"; camLbl = "Caméra"; }
        else if ("es".equals(l)) { prefix = "Sensores:"; camLbl = "Cámara"; }
        else if ("tr".equals(l)) { prefix = "Sensörler:"; camLbl = "Kamera"; }
        else if ("zh".equals(l)) { prefix = "传感器："; camLbl = "摄像头"; }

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
        if ("es".equals(l)) return "Sensores: esperando lecturas de temperatura...";
        if ("tr".equals(l)) return "Sensörler: sıcaklık verileri bekleniyor...";
        if ("zh".equals(l)) return "传感器：正在等待温度数据...";
        return "Sensors: waiting for temperature readings...";
    }

    public static String btnEnable(String l, FanCurve curve) {
        String duty = curve.quietFan1 + "% / " + curve.quietFan2 + "%";
        if ("de".equals(l)) return "Leise Lüftersteuerung AKTIVIEREN (" + duty + ")";
        if ("fr".equals(l)) return "ACTIVER le mode silencieux (" + duty + ")";
        if ("es".equals(l)) return "ACTIVAR control silencioso (" + duty + ")";
        if ("tr".equals(l)) return "Sessiz Fan Kontrolünü ETKİNLEŞTİR (" + duty + ")";
        if ("zh".equals(l)) return "开启静音风扇控制 (" + duty + ")";
        return "ENABLE Quiet Fan Control (" + duty + ")";
    }

    public static String btnDisable(String l) {
        if ("de".equals(l)) return "AUSSCHALTEN & komplett an Original-Automatik übergeben";
        if ("fr".equals(l)) return "DÉSACTIVER & rendre le contrôle au système d'origine";
        if ("es".equals(l)) return "DESACTIVAR y devolver el control al modo Auto original";
        if ("tr".equals(l)) return "KAPAT ve kontrolü tamamen orijinal otomatiğe devret";
        if ("zh".equals(l)) return "关闭并完全交回原厂自动温控";
        return "DISABLE & hand full control back to stock Auto/PID";
    }

    // --- Sensitivity Profiles & Expert Curve ---

    public static String profileName(String l, int profile) {
        if (profile == FanPrefs.PROFILE_COOL) {
            if ("de".equals(l)) return "Kühl";
            if ("fr".equals(l)) return "Frais";
            if ("es".equals(l)) return "Fresco";
            if ("tr".equals(l)) return "Serin";
            if ("zh".equals(l)) return "清凉保守";
            return "Cool";
        }
        if (profile == FanPrefs.PROFILE_EXTRA_QUIET) {
            if ("de".equals(l)) return "Extra Leise";
            if ("fr".equals(l)) return "Ultra Silencieux";
            if ("es".equals(l)) return "Extra Silencioso";
            if ("tr".equals(l)) return "Ekstra Sessiz";
            if ("zh".equals(l)) return "极致静音";
            return "Extra Quiet";
        }
        if (profile == FanPrefs.PROFILE_EXPERT) {
            if ("de".equals(l)) return "Experte";
            if ("fr".equals(l)) return "Expert";
            if ("es".equals(l)) return "Experto";
            if ("tr".equals(l)) return "Uzman";
            if ("zh".equals(l)) return "专家自定义";
            return "Expert";
        }
        // Balanced (Default)
        if ("de".equals(l)) return "Ausgewogen";
        if ("fr".equals(l)) return "Équilibré";
        if ("es".equals(l)) return "Equilibrado";
        if ("tr".equals(l)) return "Dengeli";
        if ("zh".equals(l)) return "均衡推荐";
        return "Balanced";
    }

    public static String btnProfile(String l, int profile) {
        String name = profileName(l, profile);
        if ("de".equals(l)) return "Profil: " + name + "  ▾";
        if ("fr".equals(l)) return "Profil : " + name + "  ▾";
        if ("es".equals(l)) return "Perfil: " + name + "  ▾";
        if ("tr".equals(l)) return "Profil: " + name + "  ▾";
        if ("zh".equals(l)) return "模式：" + name + "  ▾";
        return "Profile: " + name + "  ▾";
    }

    public static String profileDialogTitle(String l) {
        if ("de".equals(l)) return "Temperatur-Profil wählen";
        if ("fr".equals(l)) return "Choisir un profil thermique";
        if ("es".equals(l)) return "Seleccionar perfil térmico";
        if ("tr".equals(l)) return "Sıcaklık Profili Seçin";
        if ("zh".equals(l)) return "选择温控模式";
        return "Select Thermal Profile";
    }

    public static String profileBadgeDefault(String l) {
        if ("de".equals(l)) return "Standard";
        if ("fr".equals(l)) return "Défaut";
        if ("es".equals(l)) return "Por defecto";
        if ("tr".equals(l)) return "Varsayılan";
        if ("zh".equals(l)) return "默认";
        return "Default";
    }

    public static String btnEditExpert(String l) {
        if ("de".equals(l)) return "Experten-Kurve anpassen...";
        if ("fr".equals(l)) return "Modifier la courbe Expert...";
        if ("es".equals(l)) return "Editar curva Experto...";
        if ("tr".equals(l)) return "Uzman eğrisini düzenle...";
        if ("zh".equals(l)) return "编辑专家自定义曲线...";
        return "Customize Expert Curve...";
    }

    public static String expertDialogTitle(String l) {
        if ("de".equals(l)) return "Experten-Lüfterkurve";
        if ("fr".equals(l)) return "Courbe personnalisée (Expert)";
        if ("es".equals(l)) return "Curva personalizada (Experto)";
        if ("tr".equals(l)) return "Uzman Fan Eğrisi";
        if ("zh".equals(l)) return "专家自定义风扇曲线";
        return "Expert Fan Curve";
    }

    public static String expertTierQuiet(String l) {
        if ("de".equals(l)) return "Stufe 1 – Leise (Start)";
        if ("fr".equals(l)) return "Palier 1 – Silencieux (départ)";
        if ("es".equals(l)) return "Nivel 1 – Silencioso (inicio)";
        if ("tr".equals(l)) return "Kademe 1 – Sessiz (Başlangıç)";
        if ("zh".equals(l)) return "档位 1 – 静音起步";
        return "Tier 1 – Quiet (Start)";
    }

    public static String expertTierMid(String l) {
        if ("de".equals(l)) return "Stufe 2 – Mittel (optional)";
        if ("fr".equals(l)) return "Palier 2 – Intermédiaire (optionnel)";
        if ("es".equals(l)) return "Nivel 2 – Intermedio (opcional)";
        if ("tr".equals(l)) return "Kademe 2 – Orta (isteğe bağlı)";
        if ("zh".equals(l)) return "档位 2 – 中间档（可跳过）";
        return "Tier 2 – Middle (optional)";
    }

    public static String expertTierHigh(String l) {
        if ("de".equals(l)) return "Stufe 3 – Standard (optional)";
        if ("fr".equals(l)) return "Palier 3 – Standard (optionnel)";
        if ("es".equals(l)) return "Nivel 3 – Estándar (opcional)";
        if ("tr".equals(l)) return "Kademe 3 – Standart (isteğe bağlı)";
        if ("zh".equals(l)) return "档位 3 – 标准档（可跳过）";
        return "Tier 3 – Standard (optional)";
    }

    public static String expertHandoff(String l) {
        if ("de".equals(l)) return "Übergabe an Original Auto (max. 52 °C)";
        if ("fr".equals(l)) return "Bascule Auto d'origine (max. 52 °C)";
        if ("es".equals(l)) return "Traspaso a Auto original (máx. 52 °C)";
        if ("tr".equals(l)) return "Orijinal Auto'ya devir (maks. 52 °C)";
        if ("zh".equals(l)) return "交回原厂自动温度（最高 52 °C）";
        return "Handoff to Stock Auto (max 52 °C)";
    }

    public static String expertStateOn(String l) {
        if ("de".equals(l)) return "Aktiv";
        if ("fr".equals(l)) return "Actif";
        if ("es".equals(l)) return "Activo";
        if ("tr".equals(l)) return "Aktif";
        if ("zh".equals(l)) return "启用";
        return "ON";
    }

    public static String expertStateSkip(String l) {
        if ("de".equals(l)) return "Überspringen";
        if ("fr".equals(l)) return "Ignorer";
        if ("es".equals(l)) return "Omitir";
        if ("tr".equals(l)) return "Atla";
        if ("zh".equals(l)) return "跳过";
        return "Skip";
    }

    public static String expertSafetyNote(String l) {
        if ("de".equals(l)) return "Werksschutz (52,5 °C Hochtemp-Rampe & 57 °C Not-Aus) bleibt immer aktiv. Lüfter-Minimum: 20 % / 25 %.";
        if ("fr".equals(l)) return "La protection d'usine (52,5 °C et coupure 57 °C) reste toujours active. Minimum ventilateurs : 20 % / 25 %.";
        if ("es".equals(l)) return "La protección de fábrica (rampa 52,5 °C y corte 57 °C) sigue siempre activa. Mínimo: 20 % / 25 %.";
        if ("tr".equals(l)) return "Fabrika koruması (52,5 °C rampa ve 57 °C acil kapatma) her zaman aktiftir. Fan alt limiti: %20 / %25.";
        if ("zh".equals(l)) return "原厂过热保护（52.5 °C 提速及 57 °C 断电）始终有效。风扇最低限制为 20% / 25%。";
        return "Factory protection (52.5 °C ramp & 57 °C cutoff) always stays active. Minimum fan floor: 20% / 25%.";
    }

    public static String btnReset(String l) {
        if ("de".equals(l)) return "Standardwerte";
        if ("fr".equals(l)) return "Réinitialiser";
        if ("es".equals(l)) return "Restablecer";
        if ("tr".equals(l)) return "Sıfırla";
        if ("zh".equals(l)) return "恢复默认";
        return "Reset";
    }

    public static String btnSave(String l) {
        if ("de".equals(l)) return "Speichern & Aktivieren";
        if ("fr".equals(l)) return "Enregistrer et activer";
        if ("es".equals(l)) return "Guardar y activar";
        if ("tr".equals(l)) return "Kaydet ve Etkinleştir";
        if ("zh".equals(l)) return "保存并启用";
        return "Save & Apply";
    }

    public static String btnClose(String l) {
        if ("de".equals(l)) return "Schließen";
        if ("fr".equals(l)) return "Fermer";
        if ("es".equals(l)) return "Cerrar";
        if ("tr".equals(l)) return "Kapat";
        if ("zh".equals(l)) return "关闭";
        return "Close";
    }

    // --- Autostart on Power-On (Off / Immediate / 15s / 30s / 60s) ---

    public static String autostartShortVal(String l, int delaySec) {
        if (delaySec == FanPrefs.AUTOSTART_OFF) {
            if ("de".equals(l)) return "AUS";
            if ("fr".equals(l)) return "NON";
            if ("es".equals(l)) return "NO";
            if ("tr".equals(l)) return "KAPALI";
            if ("zh".equals(l)) return "关";
            return "OFF";
        }
        if (delaySec == FanPrefs.AUTOSTART_IMMEDIATE) {
            if ("de".equals(l)) return "Sofort";
            if ("fr".equals(l)) return "Immédiat";
            if ("es".equals(l)) return "Inmediato";
            if ("tr".equals(l)) return "Anında";
            if ("zh".equals(l)) return "立即";
            return "Immediate";
        }
        if ("de".equals(l)) return delaySec + " Sek.";
        if ("tr".equals(l)) return delaySec + " sn.";
        if ("zh".equals(l)) return delaySec + " 秒";
        return delaySec + "s";
    }

    public static String btnAutostart(String l, int delaySec) {
        String v = autostartShortVal(l, delaySec);
        if ("de".equals(l)) return "Einschalten: " + v + "  ▾";
        if ("fr".equals(l)) return "Allumage : " + v + "  ▾";
        if ("es".equals(l)) return "Encendido: " + v + "  ▾";
        if ("tr".equals(l)) return "Açılışta: " + v + "  ▾";
        if ("zh".equals(l)) return "开机自启：" + v + "  ▾";
        return "Power-on: " + v + "  ▾";
    }

    public static String autostartDialogTitle(String l) {
        if ("de".equals(l)) return "Autostart beim Einschalten";
        if ("fr".equals(l)) return "Démarrage auto à l'allumage";
        if ("es".equals(l)) return "Inicio automático al encender";
        if ("tr".equals(l)) return "Açılışta Otomatik Başlat";
        if ("zh".equals(l)) return "开机自动启动设置";
        return "Autostart on Power-On";
    }

    public static String autostartDialogNote(String l) {
        if ("de".equals(l)) return "Während einer Verzögerung läuft JMGOs Original-Steuerung, um die Startwärme abzuführen.";
        if ("fr".equals(l)) return "Pendant le délai, le mode Auto d'origine reste actif pour évacuer la chaleur initiale.";
        if ("es".equals(l)) return "Durante el retraso, el modo Auto de JMGO sigue activo para disipar el calor inicial.";
        if ("tr".equals(l)) return "Gecikme süresince ilk ısınmayı atmak için JMGO'nun orijinal kontrolü çalışır.";
        if ("zh".equals(l)) return "延迟期间将保持原厂自动温控，以便快速散去开机初期热量。";
        return "During a delay, JMGO's stock Auto/PID stays active to clear initial startup heat.";
    }

    public static String autostartOptionLabel(String l, int delaySec) {
        if (delaySec == FanPrefs.AUTOSTART_OFF) {
            if ("de".equals(l)) return "Aus (nur manuell starten)";
            if ("fr".equals(l)) return "Désactivé (démarrage manuel)";
            if ("es".equals(l)) return "Desactivado (solo manual)";
            if ("tr".equals(l)) return "Kapalı (yalnızca manuel)";
            if ("zh".equals(l)) return "关闭（仅手动开启）";
            return "Off (manual start only)";
        }
        if (delaySec == FanPrefs.AUTOSTART_IMMEDIATE) {
            if ("de".equals(l)) return "Sofort beim Einschalten";
            if ("fr".equals(l)) return "Immédiatement à l'allumage";
            if ("es".equals(l)) return "Inmediatamente al encender";
            if ("tr".equals(l)) return "Açılışta anında";
            if ("zh".equals(l)) return "开机立即启用";
            return "Immediately on power-on";
        }
        if ("de".equals(l)) return "Nach " + delaySec + " Sekunden Verzögerung";
        if ("fr".equals(l)) return "Après " + delaySec + " secondes de délai";
        if ("es".equals(l)) return "Tras " + delaySec + " segundos de retraso";
        if ("tr".equals(l)) return delaySec + " saniye gecikmeyle";
        if ("zh".equals(l)) return "开机延迟 " + delaySec + " 秒后启用";
        return "After " + delaySec + " seconds delay";
    }

    // --- Tools & Fast Cooling ---

    public static String btnTools(String l, int fastCoolRemSec) {
        if (fastCoolRemSec > 0) {
            String t = formatMinSec(fastCoolRemSec);
            if ("de".equals(l)) return "Fast Cooling: " + t + " (Stopp)";
            if ("fr".equals(l)) return "Refroid. : " + t + " (Stop)";
            if ("es".equals(l)) return "Enfriando: " + t + " (Parar)";
            if ("tr".equals(l)) return "Soğutma: " + t + " (Durdur)";
            if ("zh".equals(l)) return "快速降温：" + t + "（停止）";
            return "Fast Cooling: " + t + " (Stop)";
        }
        if ("de".equals(l)) return "Fast Cooling & Test  ▾";
        if ("fr".equals(l)) return "Refroid. & Test  ▾";
        if ("es".equals(l)) return "Enfriar y Probar  ▾";
        if ("tr".equals(l)) return "Hızlı Soğutma & Test  ▾";
        if ("zh".equals(l)) return "快速降温与测试  ▾";
        return "Fast Cooling & Test  ▾";
    }

    public static String toolsDialogTitle(String l) {
        if ("de".equals(l)) return "Fast Cooling & Lüfter-Test";
        if ("fr".equals(l)) return "Refroidissement rapide & test";
        if ("es".equals(l)) return "Enfriamiento rápido y prueba";
        if ("tr".equals(l)) return "Hızlı Soğutma ve Fan Testi";
        if ("zh".equals(l)) return "快速降温与风扇测试";
        return "Fast Cooling & Fan Test";
    }

    public static String fastCoolHeader(String l) {
        if ("de".equals(l)) return "Fast Cooling – dreht beide Lüfter 3 Min. auf 90 % zum schnellen Abkühlen (danach automatisch zurück):";
        if ("fr".equals(l)) return "Refroidissement rapide – pousse les deux ventilateurs à 90 % pendant 3 min (retour automatique ensuite) :";
        if ("es".equals(l)) return "Enfriamiento rápido – acelera ambos ventiladores al 90 % durante 3 min (luego restaura automáticamente):";
        if ("tr".equals(l)) return "Hızlı Soğutma – hızlı soğutma için her iki fanı 3 dk. %90'a çıkarır (ardından otomatik geri döner):";
        if ("zh".equals(l)) return "快速降温 – 将双风扇提速至 90% 持续 3 分钟以快速散热（结束后自动恢复）：";
        return "Fast Cooling – spins both fans to 90% for 3 min for rapid cooldown (restores automatically):";
    }

    public static String btnFastCoolStart(String l) {
        if ("de".equals(l)) return "Fast Cooling starten – 3 Min. (90 %)";
        if ("fr".equals(l)) return "Démarrer le refroid. rapide – 3 min (90 %)";
        if ("es".equals(l)) return "Iniciar enfriamiento rápido – 3 min (90 %)";
        if ("tr".equals(l)) return "Hızlı Soğutmayı Başlat – 3 dk. (90%)";
        if ("zh".equals(l)) return "开始快速降温 – 3 分钟 (90%)";
        return "Start Fast Cooling – 3 min (90%)";
    }

    public static String btnFastCoolStop(String l, int remSec) {
        String t = formatMinSec(remSec);
        if ("de".equals(l)) return "Fast Cooling jetzt stoppen (noch " + t + ")";
        if ("fr".equals(l)) return "Arrêter le refroidissement (" + t + " restantes)";
        if ("es".equals(l)) return "Detener enfriamiento (" + t + " restantes)";
        if ("tr".equals(l)) return "Hızlı Soğutmayı Durdur (" + t + " kaldı)";
        if ("zh".equals(l)) return "立即停止快速降温（剩余 " + t + "）";
        return "Stop Fast Cooling now (" + t + " left)";
    }

    // --- Language Button & Dialog ---

    public static String btnLanguage(String l, String prefLang) {
        String val;
        if (FanPrefs.LANG_AUTO.equals(prefLang)) {
            String code = "EN";
            if ("de".equals(l)) code = "DE";
            else if ("fr".equals(l)) code = "FR";
            else if ("es".equals(l)) code = "ES";
            else if ("tr".equals(l)) code = "TR";
            else if ("zh".equals(l)) code = "中文";

            if ("de".equals(l)) val = "System (" + code + ")";
            else if ("fr".equals(l)) val = "Système (" + code + ")";
            else if ("es".equals(l)) val = "Sistema (" + code + ")";
            else if ("tr".equals(l)) val = "Sistem (" + code + ")";
            else if ("zh".equals(l)) val = "跟随系统 (" + code + ")";
            else val = "Auto (" + code + ")";
        } else if (FanPrefs.LANG_DE.equals(prefLang)) {
            val = "Deutsch";
        } else if (FanPrefs.LANG_FR.equals(prefLang)) {
            val = "Français";
        } else if (FanPrefs.LANG_ES.equals(prefLang)) {
            val = "Español";
        } else if (FanPrefs.LANG_TR.equals(prefLang)) {
            val = "Türkçe";
        } else if (FanPrefs.LANG_ZH.equals(prefLang)) {
            val = "中文";
        } else {
            val = "English";
        }
        if ("de".equals(l)) return "Sprache: " + val;
        if ("fr".equals(l)) return "Langue : " + val;
        if ("es".equals(l)) return "Idioma: " + val;
        if ("tr".equals(l)) return "Dil: " + val;
        if ("zh".equals(l)) return "语言：" + val;
        return "Language: " + val;
    }

    public static String langDialogTitle(String l) {
        if ("de".equals(l)) return "Sprache wählen";
        if ("fr".equals(l)) return "Choisir la langue";
        if ("es".equals(l)) return "Seleccionar idioma";
        if ("tr".equals(l)) return "Dil Seçin";
        if ("zh".equals(l)) return "选择语言";
        return "Select Language";
    }

    public static String langAutoOption(String l) {
        String sys = Locale.getDefault().getLanguage();
        String code = "EN";
        if ("de".equalsIgnoreCase(sys)) code = "DE";
        else if ("fr".equalsIgnoreCase(sys)) code = "FR";
        else if ("es".equalsIgnoreCase(sys)) code = "ES";
        else if ("tr".equalsIgnoreCase(sys)) code = "TR";
        else if ("zh".equalsIgnoreCase(sys)) code = "中文";

        if ("de".equals(l)) return "Systemsprache (" + code + ")";
        if ("fr".equals(l)) return "Langue du système (" + code + ")";
        if ("es".equals(l)) return "Idioma del sistema (" + code + ")";
        if ("tr".equals(l)) return "Sistem dili (" + code + ")";
        if ("zh".equals(l)) return "跟随系统 (" + code + ")";
        return "System default (" + code + ")";
    }

    // --- Individual Fan Test ---

    public static String testHeaderIdle(String l) {
        if ("de".equals(l)) return "Einzel-Lüftertest (5 Sek. auf 75 %, danach automatisch zurück):";
        if ("fr".equals(l)) return "Test individuel des ventilateurs (75 % pendant 5 s, puis retour auto) :";
        if ("es".equals(l)) return "Prueba individual de ventiladores (75 % durante 5 s y restaurar):";
        if ("tr".equals(l)) return "Tekli fan testi (5 sn. %75, ardından otomatik geri döner):";
        if ("zh".equals(l)) return "单独风扇测试（提速至 75% 持续 5 秒，随后自动恢复）：";
        return "Individual fan test (75% for 5 sec, then restores automatically):";
    }

    public static String testHeaderRunning(String l, String name, int sec) {
        Locale loc = localeFor(l);
        if ("de".equals(l)) return String.format(loc, "TEST LÄUFT: %s – noch %d Sek. ...", name, sec);
        if ("fr".equals(l)) return String.format(loc, "TEST EN COURS : %s – %d s ...", name, sec);
        if ("es".equals(l)) return String.format(loc, "PROBANDO: %s – %d s ...", name, sec);
        if ("tr".equals(l)) return String.format(loc, "TEST EDİLİYOR: %s – %d sn. ...", name, sec);
        if ("zh".equals(l)) return String.format(loc, "正在测试：%s – 剩余 %d 秒...", name, sec);
        return String.format(loc, "TESTING: %s – %d sec left...", name, sec);
    }

    public static String testUnavailable(String l) {
        if ("de".equals(l)) return "Lüftertest nicht möglich – keine Verbindung zum Systemdienst.";
        if ("fr".equals(l)) return "Test impossible – non connecté au service système.";
        if ("es".equals(l)) return "Prueba no disponible – sin conexión al servicio del sistema.";
        if ("tr".equals(l)) return "Fan testi yapılamıyor – sistem servisine bağlantı yok.";
        if ("zh".equals(l)) return "无法进行风扇测试 – 未连接到系统服务。";
        return "Fan test unavailable – not connected to system service.";
    }

    public static String btnTestFan1(String l) {
        if ("de".equals(l)) return "Lüfter 1 (75%)";
        if ("fr".equals(l)) return "Ventil. 1 (75%)";
        if ("es".equals(l)) return "Ventil. 1 (75%)";
        if ("tr".equals(l)) return "Fan 1 (75%)";
        if ("zh".equals(l)) return "风扇 1 (75%)";
        return "Fan 1 (75%)";
    }

    public static String btnTestFan2(String l) {
        if ("de".equals(l)) return "Lüfter 2 (75%)";
        if ("fr".equals(l)) return "Ventil. 2 (75%)";
        if ("es".equals(l)) return "Ventil. 2 (75%)";
        if ("tr".equals(l)) return "Fan 2 (75%)";
        if ("zh".equals(l)) return "风扇 2 (75%)";
        return "Fan 2 (75%)";
    }

    public static String btnTestBoth(String l) {
        if ("de".equals(l)) return "Beide (75%)";
        if ("fr".equals(l)) return "Les deux (75%)";
        if ("es".equals(l)) return "Ambos (75%)";
        if ("tr".equals(l)) return "İkisi (75%)";
        if ("zh".equals(l)) return "双风扇 (75%)";
        return "Both (75%)";
    }

    public static String testNameFan1(String l) {
        if ("de".equals(l)) return "Lüfter 1 (75% / 25%)";
        if ("fr".equals(l)) return "Ventil. 1 (75% / 25%)";
        if ("es".equals(l)) return "Ventil. 1 (75% / 25%)";
        if ("tr".equals(l)) return "Fan 1 (75% / 25%)";
        if ("zh".equals(l)) return "风扇 1 (75% / 25%)";
        return "Fan 1 (75% / 25%)";
    }

    public static String testNameFan2(String l) {
        if ("de".equals(l)) return "Lüfter 2 (20% / 75%)";
        if ("fr".equals(l)) return "Ventil. 2 (20% / 75%)";
        if ("es".equals(l)) return "Ventil. 2 (20% / 75%)";
        if ("tr".equals(l)) return "Fan 2 (20% / 75%)";
        if ("zh".equals(l)) return "风扇 2 (20% / 75%)";
        return "Fan 2 (20% / 75%)";
    }

    public static String testNameBoth(String l) {
        if ("de".equals(l)) return "Beide Lüfter (75% / 75%)";
        if ("fr".equals(l)) return "Deux ventil. (75% / 75%)";
        if ("es".equals(l)) return "Ambos ventil. (75% / 75%)";
        if ("tr".equals(l)) return "Her İki Fan (75% / 75%)";
        if ("zh".equals(l)) return "双风扇 (75% / 75%)";
        return "Both Fans (75% / 75%)";
    }

    public static String safetyFooter(String l, FanCurve curve) {
        String summary = curve.formatShortSummary(modeStockAutoShort(l));
        String pname = profileName(l, curve.profile);
        if ("de".equals(l)) {
            return "Aktive Kurve (" + pname + "):   " + summary +
                    "\nHysterese 1,5 °C  •  Standby / Fehler / DMD ≥ " + (int) curve.dmdHandoffTemp +
                    " °C → sofortige Übergabe an Original Auto/PID (57 °C Werksschutz immer aktiv).";
        }
        if ("fr".equals(l)) {
            return "Courbe active (" + pname + ") :   " + summary +
                    "\nHystérésis 1,5 °C  •  Veille / erreur / DMD ≥ " + (int) curve.dmdHandoffTemp +
                    " °C → bascule immédiate vers Auto/PID d'origine (coupure 57 °C toujours active).";
        }
        if ("es".equals(l)) {
            return "Curva activa (" + pname + "):   " + summary +
                    "\nHistéresis 1,5 °C  •  Reposo / error / DMD ≥ " + (int) curve.dmdHandoffTemp +
                    " °C → traspaso inmediato a Auto/PID original (corte de 57 °C siempre activo).";
        }
        if ("tr".equals(l)) {
            return "Aktif eğri (" + pname + "):   " + summary +
                    "\n1,5 °C histerezis  •  Bekleme / hata / DMD ≥ " + (int) curve.dmdHandoffTemp +
                    " °C → anında orijinal Auto/PID'e devredilir (57 °C fabrika koruması her zaman aktif).";
        }
        if ("zh".equals(l)) {
            return "当前曲线（" + pname + "）：  " + summary +
                    "\n1.5 °C 滞回  •  待机 / 异常 / DMD ≥ " + (int) curve.dmdHandoffTemp +
                    " °C → 立即交回原厂自动/PID（57 °C 过热断电保护始终有效）。";
        }
        return "Active curve (" + pname + "):   " + summary +
                "\n1.5 °C hysteresis  •  Standby / error / DMD ≥ " + (int) curve.dmdHandoffTemp +
                " °C → immediate handoff to stock Auto/PID (57 °C factory cutoff always active).";
    }

    // --- Disclaimer (First Launch) ---

    public static String disclaimerTitle(String l) {
        if ("de".equals(l)) return "Wichtige Hinweise vor der ersten Nutzung";
        if ("fr".equals(l)) return "Avis importants avant la première utilisation";
        if ("es".equals(l)) return "Avisos importantes antes del primer uso";
        if ("tr".equals(l)) return "İlk Kullanımdan Önce Önemli Uyarılar";
        if ("zh".equals(l)) return "首次使用前的重要声明";
        return "Important Notice Before First Use";
    }

    public static String disclaimerBody(String l) {
        if ("de".equals(l)) {
            return "• Inoffizielles Community-Projekt: Diese Open-Source-App steht in keinerlei Verbindung zu JMGO.\n\n" +
                    "• Thermische Sicherheit & Garantie: Das Anpassen der Lüfterdrehzahl bei einem Laser-Beamer erfolgt auf eigene Gefahr und kann bei Schäden zum Verlust der Herstellergarantie führen. Die App überwacht alle Laser- und DMD-Sensoren und übergibt bei hohen Temperaturen, Fehlern oder im Standby automatisch an JMGOs Original-Steuerung (57 °C Not-Aus bleibt immer aktiv).\n\n" +
                    "• Hinweis zu zukünftigen Updates: Ein zukünftiges offizielles Firmware-Update von JMGO kann den Zugriff auf den internen Systemdienst sperren und diese App unbrauchbar machen. In diesem Fall läuft einfach wieder JMGOs eigene Lüftersteuerung weiter.";
        }
        if ("fr".equals(l)) {
            return "• Projet communautaire non officiel : cette application open-source n'est pas affiliée à JMGO.\n\n" +
                    "• Sécurité thermique et garantie : modifier la régulation des ventilateurs d'un projecteur laser se fait à vos propres risques et peut annuler la garantie constructeur en cas de dommage. L'application surveille tous les capteurs laser/DMD et rend automatiquement la main au système d'origine en cas de température élevée, d'erreur ou en veille (la coupure à 57 °C reste toujours active).\n\n" +
                    "• Mises à jour du firmware : une future mise à jour officielle de JMGO pourrait bloquer l'accès au service système et rendre cette application inutilisable. Le cas échéant, le mode Auto d'origine continuera simplement de fonctionner normalement.";
        }
        if ("es".equals(l)) {
            return "• Proyecto comunitario no oficial: Esta aplicación de código abierto no está afiliada ni respaldada por JMGO.\n\n" +
                    "• Seguridad térmica y garantía: Ajustar la velocidad de los ventiladores en un proyector láser es bajo tu propia responsabilidad y puede anular la garantía del fabricante en caso de daños. La app supervisa todos los sensores láser y DMD y devuelve automáticamente el control al sistema original de JMGO ante temperaturas elevadas, errores o en reposo (el corte térmico de 57 °C sigue siempre activo).\n\n" +
                    "• Futuras actualizaciones de firmware: Una futura actualización oficial de JMGO podría restringir el acceso al servicio interno del sistema y dejar esta aplicación inutilizable. En ese caso, el proyector volverá simplemente al control nativo de JMGO.";
        }
        if ("tr".equals(l)) {
            return "• Resmi olmayan topluluk projesi: Bu açık kaynaklı uygulama JMGO ile hiçbir şekilde bağlantılı değildir.\n\n" +
                    "• Termal güvenlik ve garanti: Yüksek güçlü bir lazer projektörde fan hızını değiştirmek tamamen kendi sorumluluğunuzdadır ve donanım hasarı durumunda üretici garantisini geçersiz kılabilir. Uygulama tüm lazer ve DMD sensörlerini izler; yüksek sıcaklıkta, hata durumunda veya bekleme modunda kontrolü otomatik olarak JMGO'nun orijinal sistemine devreder (57 °C fabrika koruması her zaman aktiftir).\n\n" +
                    "• Gelecek yazılım güncellemeleri: Gelecekteki resmi bir JMGO firmware güncellemesi sistem servisine erişimi kısıtlayıp bu uygulamayı kullanılamaz hale getirebilir. Böyle bir durumda projektör normal şekilde JMGO'nun kendi fan kontrolüyle çalışmaya devam eder.";
        }
        if ("zh".equals(l)) {
            return "• 非官方开源社区项目：本开源应用与坚果（JMGO）官方没有任何关联。\n\n" +
                    "• 散热安全与保修提示：调整激光投影仪风扇转速需自行承担风险，若发生硬件损坏可能导致官方保修失效。本应用持续监控全部激光与 DMD 传感器，当温度升高至阈值、发生异常或进入待机时，会自动交回原厂自动温控（57 °C 原厂高温断电保护始终有效）。\n\n" +
                    "• 后续固件更新提示：坚果（JMGO）未来的官方固件更新可能会限制对内部系统服务的访问，从而导致本应用无法使用。若发生该情况，投影仪将自动继续使用原厂风扇控制。";
        }
        return "• Unofficial community project: This open-source app is not affiliated with, endorsed by, or supported by JMGO.\n\n" +
                "• Thermal safety & warranty: Adjusting fan behavior on a high-power laser projector is at your own risk and may void your manufacturer warranty if hardware damage occurs. The app continuously monitors all laser and DMD sensors and automatically hands control back to JMGO's stock Auto/PID at high temperatures, on error, or in standby (factory 57 °C cutoff always remains active).\n\n" +
                "• Future firmware updates: A future official JMGO firmware update may restrict access to the internal system service and render this app unusable. If that happens, the projector will simply fall back to JMGO's native fan control.";
    }

    public static String disclaimerAccept(String l) {
        if ("de".equals(l)) return "Verstanden & Akzeptieren";
        if ("fr".equals(l)) return "J'ai compris et j'accepte";
        if ("es".equals(l)) return "Entendido y Aceptar";
        if ("tr".equals(l)) return "Anladım ve Kabul Ediyorum";
        if ("zh".equals(l)) return "我已了解并同意";
        return "I Understand & Accept";
    }

    public static String disclaimerDecline(String l) {
        if ("de".equals(l)) return "Ablehnen & Beenden";
        if ("fr".equals(l)) return "Refuser et quitter";
        if ("es".equals(l)) return "Rechazar y Salir";
        if ("tr".equals(l)) return "Reddet ve Çık";
        if ("zh".equals(l)) return "拒绝并退出";
        return "Decline & Exit";
    }

    // --- GitHub Update Checker & Installer ---

    public static String updateAvailable(String l, String newVer) {
        if ("de".equals(l)) return "Neues Update verfügbar: v" + newVer + " – Jetzt herunterladen & installieren";
        if ("fr".equals(l)) return "Nouvelle mise à jour disponible : v" + newVer + " – Télécharger et installer";
        if ("es".equals(l)) return "Nueva actualización disponible: v" + newVer + " – Descargar e instalar ahora";
        if ("tr".equals(l)) return "Yeni güncelleme mevcut: v" + newVer + " – Şimdi indir ve yükle";
        if ("zh".equals(l)) return "发现新版本：v" + newVer + " – 点击立即下载并安装";
        return "Update available: v" + newVer + " – Download & Install Now";
    }

    public static String updateAvailableManual(String l, String newVer) {
        if ("de".equals(l)) return "Neues Update verfügbar: v" + newVer + " (auf GitHub: Mekrip/Iris-QuietFan)";
        if ("fr".equals(l)) return "Nouvelle mise à jour disponible : v" + newVer + " (sur GitHub : Mekrip/Iris-QuietFan)";
        if ("es".equals(l)) return "Nueva actualización disponible: v" + newVer + " (en GitHub: Mekrip/Iris-QuietFan)";
        if ("tr".equals(l)) return "Yeni güncelleme mevcut: v" + newVer + " (GitHub: Mekrip/Iris-QuietFan)";
        if ("zh".equals(l)) return "发现新版本：v" + newVer + "（GitHub: Mekrip/Iris-QuietFan）";
        return "Update available: v" + newVer + " (on GitHub: Mekrip/Iris-QuietFan)";
    }

    public static String updateDownloading(String l, int pct) {
        if ("de".equals(l)) return "Lade Update herunter... " + (pct >= 0 ? pct + "%" : "");
        if ("fr".equals(l)) return "Téléchargement de la mise à jour... " + (pct >= 0 ? pct + "%" : "");
        if ("es".equals(l)) return "Descargando actualización... " + (pct >= 0 ? pct + "%" : "");
        if ("tr".equals(l)) return "Güncelleme indiriliyor... " + (pct >= 0 ? pct + "%" : "");
        if ("zh".equals(l)) return "正在下载更新... " + (pct >= 0 ? pct + "%" : "");
        return "Downloading update... " + (pct >= 0 ? pct + "%" : "");
    }

    public static String updateNeedPermission(String l) {
        if ("de".equals(l)) return "Bitte „Unbekannte Apps installieren“ für Iris QuietFan erlauben und danach erneut auf Update klicken.";
        if ("fr".equals(l)) return "Veuillez autoriser « Installer des applis inconnues » pour Iris QuietFan puis cliquer à nouveau.";
        if ("es".equals(l)) return "Permite «Instalar aplicaciones desconocidas» para Iris QuietFan y vuelve a pulsar Actualizar.";
        if ("tr".equals(l)) return "Lütfen Iris QuietFan için \"Bilinmeyen uygulamaları yükle\" iznini verin ve tekrar tıklayın.";
        if ("zh".equals(l)) return "请先在系统设置中允许 Iris QuietFan“安装未知应用”，然后再次点击更新。";
        return "Please allow \"Install unknown apps\" for Iris QuietFan, then click Update again.";
    }

    public static String updateError(String l, String err) {
        if ("de".equals(l)) return "Update-Fehler: " + err;
        if ("fr".equals(l)) return "Erreur de mise à jour : " + err;
        if ("es".equals(l)) return "Error de actualización: " + err;
        if ("tr".equals(l)) return "Güncelleme hatası: " + err;
        if ("zh".equals(l)) return "更新失败：" + err;
        return "Update failed: " + err;
    }

    public static String btnCheckUpdate(String l, boolean checking, String statusNote) {
        if (checking) {
            if ("de".equals(l)) return "Suche Updates...";
            if ("fr".equals(l)) return "Vérification...";
            if ("es".equals(l)) return "Buscando...";
            if ("tr".equals(l)) return "Kontrol ediliyor...";
            if ("zh".equals(l)) return "正在检查更新...";
            return "Checking updates...";
        }
        if (statusNote != null && !statusNote.isEmpty()) {
            return statusNote;
        }
        if ("de".equals(l)) return "Nach Updates suchen";
        if ("fr".equals(l)) return "Vérifier les mises à jour";
        if ("es".equals(l)) return "Buscar actualizaciones";
        if ("tr".equals(l)) return "Güncellemeleri kontrol et";
        if ("zh".equals(l)) return "检查更新";
        return "Check for updates";
    }

    public static String updateUpToDate(String l) {
        if ("de".equals(l)) return "App ist aktuell ✓";
        if ("fr".equals(l)) return "Application à jour ✓";
        if ("es".equals(l)) return "App actualizada ✓";
        if ("tr".equals(l)) return "Uygulama güncel ✓";
        if ("zh".equals(l)) return "已是最新版本 ✓";
        return "App is up to date ✓";
    }

    // --- Remote Announcements ---

    public static String btnDismissAnnouncement(String l) {
        if ("de".equals(l)) return "OK / Ausblenden";
        if ("fr".equals(l)) return "OK / Masquer";
        if ("es".equals(l)) return "OK / Ocultar";
        if ("tr".equals(l)) return "Tamam / Gizle";
        if ("zh".equals(l)) return "知道了 / 关闭";
        return "OK / Dismiss";
    }

    // --- Service Status & Notifications ---

    public static String svcStatusActive(String l, int tier, int f1, int f2, double maxLaser) {
        Locale loc = localeFor(l);
        if ("de".equals(l)) {
            String tn = tier == 0 ? "Leise" : (tier == 1 ? "Mittel" : "Standard");
            return String.format(loc, "%s: %d%% / %d%% (Laser %.1f °C)", tn, f1, f2, maxLaser);
        }
        if ("fr".equals(l)) {
            String tn = tier == 0 ? "Silencieux" : (tier == 1 ? "Moyen" : "Standard");
            return String.format(loc, "%s : %d%% / %d%% (Laser %.1f °C)", tn, f1, f2, maxLaser);
        }
        if ("es".equals(l)) {
            String tn = tier == 0 ? "Silencioso" : (tier == 1 ? "Medio" : "Estándar");
            return String.format(loc, "%s: %d%% / %d%% (Láser %.1f °C)", tn, f1, f2, maxLaser);
        }
        if ("tr".equals(l)) {
            String tn = tier == 0 ? "Sessiz" : (tier == 1 ? "Orta" : "Standart");
            return String.format(loc, "%s: %d%% / %d%% (Lazer %.1f °C)", tn, f1, f2, maxLaser);
        }
        if ("zh".equals(l)) {
            String tn = tier == 0 ? "静音" : (tier == 1 ? "中档" : "标准");
            return String.format(loc, "%s：%d%% / %d%%（激光 %.1f °C）", tn, f1, f2, maxLaser);
        }
        String tn = tier == 0 ? "Quiet" : (tier == 1 ? "Mid" : "Standard");
        return String.format(loc, "%s: %d%% / %d%% (Laser %.1f °C)", tn, f1, f2, maxLaser);
    }

    public static String svcStatusStartupDelay(String l, int remSec) {
        if ("de".equals(l)) return "Einschalt-Verzögerung: noch " + remSec + " Sek. (Original Auto)";
        if ("fr".equals(l)) return "Délai au démarrage : " + remSec + " s (Auto d'origine)";
        if ("es".equals(l)) return "Retraso de inicio: " + remSec + " s (Auto original)";
        if ("tr".equals(l)) return "Başlangıç gecikmesi: " + remSec + " sn. (Orijinal Auto)";
        if ("zh".equals(l)) return "开机延迟中：剩余 " + remSec + " 秒（原厂自动）";
        return "Startup delay: " + remSec + "s left (Stock Auto)";
    }

    public static String svcStatusFastCool(String l, int remSec) {
        String t = formatMinSec(remSec);
        if ("de".equals(l)) return "Fast Cooling (90% / 90%) – noch " + t;
        if ("fr".equals(l)) return "Refroidissement rapide (90% / 90%) – " + t;
        if ("es".equals(l)) return "Enfriamiento rápido (90% / 90%) – " + t;
        if ("tr".equals(l)) return "Hızlı Soğutma (90% / 90%) – " + t;
        if ("zh".equals(l)) return "快速降温 (90% / 90%) – 剩余 " + t;
        return "Fast Cooling (90% / 90%) – " + t + " left";
    }

    public static String svcStatusWarmHandoff(String l, double maxLaser, double dmd) {
        Locale loc = localeFor(l);
        if ("de".equals(l)) return String.format(loc, "Warm (Laser %.1f °C / DMD %.1f °C) – Original Auto aktiv", maxLaser, dmd);
        if ("fr".equals(l)) return String.format(loc, "Chaud (Laser %.1f °C / DMD %.1f °C) – Auto d'origine actif", maxLaser, dmd);
        if ("es".equals(l)) return String.format(loc, "Caliente (Láser %.1f °C / DMD %.1f °C) – Auto original activo", maxLaser, dmd);
        if ("tr".equals(l)) return String.format(loc, "Sıcak (Lazer %.1f °C / DMD %.1f °C) – Orijinal Auto aktif", maxLaser, dmd);
        if ("zh".equals(l)) return String.format(loc, "温度较高（激光 %.1f °C / DMD %.1f °C）– 已切换原厂自动", maxLaser, dmd);
        return String.format(loc, "Warm (Laser %.1f °C / DMD %.1f °C) – Stock Auto active", maxLaser, dmd);
    }

    public static String svcStatusStandby(String l) {
        if ("de".equals(l)) return "Standby: an Original-Automatik übergeben";
        if ("fr".equals(l)) return "Veille : contrôle rendu au mode Auto d'origine";
        if ("es".equals(l)) return "Reposo: control devuelto al modo Auto original";
        if ("tr".equals(l)) return "Bekleme modu: kontrol orijinal otomatiğe devredildi";
        if ("zh".equals(l)) return "待机：已交回原厂自动温控";
        return "Standby: handed back to stock Auto";
    }

    public static String svcStatusSensorError(String l) {
        if ("de".equals(l)) return "Sensor-Lesefehler – Original Auto aktiv";
        if ("fr".equals(l)) return "Erreur capteur – Auto d'origine actif";
        if ("es".equals(l)) return "Error de sensor – Auto original activo";
        if ("tr".equals(l)) return "Sensör okuma hatası – Orijinal Auto aktif";
        if ("zh".equals(l)) return "传感器读取失败 – 已切换原厂自动";
        return "Sensor read error – Stock Auto active";
    }

    public static String svcStatusControlError(String l) {
        if ("de".equals(l)) return "Steuerungsfehler – Original Auto aktiv";
        if ("fr".equals(l)) return "Erreur de contrôle – Auto d'origine actif";
        if ("es".equals(l)) return "Error de control – Auto original activo";
        if ("tr".equals(l)) return "Kontrol hatası – Orijinal Auto aktif";
        if ("zh".equals(l)) return "控制异常 – 已切换原厂自动";
        return "Control error – Stock Auto active";
    }

    public static String notifChannelName(String l) {
        if ("de".equals(l)) return "Iris QuietFan Steuerung";
        if ("fr".equals(l)) return "Contrôle Iris QuietFan";
        if ("es".equals(l)) return "Control Iris QuietFan";
        if ("tr".equals(l)) return "Iris QuietFan Kontrolü";
        if ("zh".equals(l)) return "Iris QuietFan 风扇控制";
        return "Iris QuietFan Control";
    }

    public static String notifChannelDesc(String l) {
        if ("de".equals(l)) return "Temperaturüberwachte Lüftersteuerung";
        if ("fr".equals(l)) return "Régulation thermique des ventilateurs";
        if ("es".equals(l)) return "Control térmico de ventiladores del proyector";
        if ("tr".equals(l)) return "Sıcaklık kontrollü projektör fan yönetimi";
        if ("zh".equals(l)) return "投影仪温度监控风扇控制";
        return "Temperature-monitored projector fan control";
    }
}
