# Iris QuietFan

[English](../README.md) | **Deutsch** | [Français](README.fr.md) | [Español](README.es.md) | [Türkçe](README.tr.md) | [中文](README.zh.md)

Eine unabhängige Open-Source-App für Android TV / Google TV, die die flüsterleise, temperaturüberwachte Lüftersteuerung (`20 % / 25 %`) auf dem **JMGO Iris Ultra** wiederherstellt, nachdem Firmware `V1.1.51.4` das Lüfter-Minimum auf `30 % / 35 %` angehoben hat - **ohne Root, ohne entsperrten Bootloader und ohne PC im Hintergrund**.

> [!WARNING]
> **Haftungsausschluss & Sicherheitshinweis**
> - Dies ist ein **inoffizielles, unabhängiges Community-Projekt** und steht in **keinerlei Verbindung** zu JMGO (Shenzhen Holatek Co., Ltd.).
> - Auch wenn die App den Beamer **nicht rootet** und keine System- oder Firmware-Dateien verändert, birgt jede Anpassung der Lüftersteuerung bei einem leistungsstarken Laser-Projektor thermische Risiken und **kann bei einem Hardware-Schaden zum Verlust der Herstellergarantie führen**.
> - **Nutzung auf eigene Gefahr.** Du kannst die Steuerung jederzeit mit einem Klick (oder durch Deinstallation der App) wieder zu 100 % an JMGOs eigene Automatik übergeben.

---

## Inhaltsverzeichnis

- [Warum diese App entstanden ist](#warum-diese-app-entstanden-ist)
- [Kompatibilität](#kompatibilität)
- [Quick-Start (für Einsteiger)](#quick-start-für-einsteiger)
- [Thermische Sicherheitskurve](#thermische-sicherheitskurve)
- [Technischer Hintergrund (für Erfahrene und Entwickler)](#technischer-hintergrund-für-erfahrene-und-entwickler)
- [Selbst bauen (Build from Source)](#selbst-bauen-build-from-source)
- [Lizenz](#lizenz)

---

## Warum diese App entstanden ist

Mit dem Firmware-Update `V1.1.51.4` wurde beim JMGO Iris Ultra die Mindest-Lüfterdrehzahl im Regelbetrieb von `20 % / 25 %` auf `30 % / 35 %` angehoben. Dadurch sind die Lüfter selbst dann deutlich hörbar, wenn die Laser-Dioden entspannt bei `~36-39 °C` laufen (rund 10 °C unterhalb der eigenen PID-Zieltemperatur von `48 °C`).

**Iris QuietFan** läuft direkt auf dem Beamer als schlanke Google-TV-App mit Hintergrund-Temperaturüberwachung:
- Stellt im kühlen Betrieb die ursprüngliche, flüsterleise Stufe **`20 % / 25 %`** wieder her.
- Regelt bei steigender Temperatur sanft hoch (mit `1,5 °C` Hysterese gegen ständiges Auf- und Abregeln).
- **Übergibt automatisch die volle Kontrolle zurück an JMGOs Original-Auto/PID**, sobald die Laser-Temperatur `≥ 49,0 °C` oder der DMD `≥ 60,0 °C` erreicht, ein Sensor-Lesefehler auftritt, der Beamer in den Standby geht oder du die App ausschaltest.
- Der werksseitige Überhitzungsschutz (`52,5 °C → 45 %` bis `55,5 °C → 95 %` sowie die Notabschaltung bei `57 °C` Laser / `71 °C` DMD) bleibt vollständig unangetastet.

---

## Kompatibilität

| Modell | Plattform / Firmware | Status |
|---|---|---|
| **JMGO Iris Ultra** (`KD21AN`) | Android 14 / Google TV, `V1.1.51.4` | **Getestet & bestätigt** |
| **JMGO Iris Ultra Max** (`KD11AX`) | Android 14 / Google TV, `V1.1.51.4` | **Sehr wahrscheinlich kompatibel** *(noch ungetestet - nutzt dieselbe `shillong`-Plattform, dasselbe `30/35 %`-PID-Minimum und denselben Middleware-Dienst; die App unterstützt automatisch sowohl 3 als auch 4 Laser-Sensoren)* |

> Falls du **Iris QuietFan** auf einem **Iris Ultra Max** oder einer anderen Firmware-Version testest, teile deine Erfahrung gerne per Issue oder Discussion!

---

## Quick-Start (für Einsteiger)

### 1. APK herunterladen
Lade dir die aktuelle `IrisQuietFan.apk` aus den **Releases** dieses Repositories herunter (oder baue sie dir selbst über die Entwickler-Anleitung weiter unten).

### 2. APK auf dem Beamer installieren

#### Weg A: Per USB-Stick (am einfachsten - ohne zusätzliche Apps)
1. Kopiere `IrisQuietFan.apk` auf einen USB-Stick und stecke ihn in den USB-Anschluss des Beamers.
2. Öffne auf Google TV die bereits vorinstallierte JMGO-App **Dateiverwaltung**.
3. Öffne deinen USB-Stick, wähle `IrisQuietFan.apk` aus und bestätige **Installieren**.

#### Weg B: Kabellos vom Smartphone
1. Installiere die App **Send Files to TV** (Play Store) auf deinem Smartphone und auf dem Beamer.
2. Sende `IrisQuietFan.apk` vom Handy an den Beamer.
3. Öffne die empfangene Datei am Beamer und klicke auf **Installieren**.

#### Weg C: Per ADB vom PC
```bash
adb connect <BEAMER_IP>:<PORT>
adb install -r IrisQuietFan.apk
# Optional: Stromsparmodus (Doze) für die App deaktivieren
adb shell dumpsys deviceidle whitelist +org.irisquietfan.app
```

### 3. Bedienung mit der JMGO-Fernbedienung
1. Öffne **Iris QuietFan** im App-Menü deines Beamers. Beim ersten Start erscheinen die **wichtigen Hinweise (Disclaimer)**, die einmalig bestätigt werden müssen (die Sprache lässt sich bereits dort umschalten).
2. Prüfe oben rechts den Status: Dort sollte **● Verbunden mit Systemdienst** stehen und direkt darunter deine Live-Temperaturen (**Laser Max**, **DMD Chip**, **Lüfter 1 / 2**).
3. Drücke auf **Leise Lüftersteuerung AKTIVIEREN (20% / 25%)**:
   - Beide Lüfter regeln sofort auf leise `20 % / 25 %` herunter (solange der Beamer kühl ist).
   - Du kannst die App jetzt einfach über die Home-Taste verlassen und normal Netflix, YouTube oder HDMI nutzen - die Temperaturüberwachung läuft im Hintergrund weiter.
4. **Weitere Einstellungen & Funktionen in der App:**
   - **Temperatur-Profile & Experten-Modus:** Wähle zwischen **Kühl**, **Ausgewogen (Standard)**, **Extra Leise** oder **Experte** (alle Schwellwerte & Lüfterstufen frei einstellbar, inkl. ein-/ausschaltbarer Zwischenstufe). Alle Voreinstellungen starten leise bei `20 % / 25 %`.
   - **Autostart beim Einschalten:** Wählbar zwischen **Aus**, **Sofort**, **15 Sek.**, **30 Sek.** oder **60 Sek. Verzögerung** (während einer Verzögerung läuft JMGOs Original-Steuerung weiter, um die Startwärme abzuführen).
   - **Fast Cooling & Einzel-Lüftertest:** Startet **Fast Cooling** (`90 % / 90 %` für **3 Minuten**, jederzeit abbrechbar) zum schnellen Abkühlen nach langen Sessions, oder testet **Lüfter 1**, **Lüfter 2** oder **Beide** für 5 Sekunden bei `75 %`.
   - **Sprach-Menü (mit Flaggen):** Nutzt standardmäßig die Systemsprache (`Deutsch`, `English`, `Français`, `Español`, `Türkçe`, `中文`; Fallback ist `English`) und lässt sich bequem über das Flaggen-Auswahlmenü umschalten.
   - **Nach Updates suchen (Direkt-Updater):** Prüft beim Start automatisch (oder manuell per Button) auf neue GitHub-Releases. Ist eine neuere Version verfügbar, erscheint ein blauer Banner, mit dem die neue APK direkt auf dem Beamer heruntergeladen und installiert werden kann (Android fragt einmalig nach der Berechtigung *„Unbekannte Apps installieren“*).
5. **Jederzeit zurück zur Original-Steuerung:**
   - Ein Klick auf **AUSSCHALTEN & komplett an Original-Automatik übergeben** stoppt den Dienst sofort und gibt 100 % an JMGOs eigene Automatik zurück.
   - Auch nach einer Deinstallation bleiben keinerlei Änderungen auf dem Beamer zurück.

---

## Thermische Sicherheitskurve

Der Hintergrunddienst liest alle **3 Sekunden** die internen Laser-NTC-Sensoren (`L1-L3`, beim Ultra Max zusätzlich `L4`) sowie den DMD-Sensor aus. Alle Voreinstellungen starten leise bei `20 % / 25 %` und unterscheiden sich darin, wann sie hochregeln bzw. an JMGO übergeben:

| Profil | Leise-Stufe | Mittel- / Standard-Stufe | Übergabe an JMGO Original Auto/PID |
|---|---|---|---|
| **Kühl** | `< 43,0 °C` → `20 % / 25 %` | `43,0 - 45,9 °C` → `30 % / 35 %` | **Laser `≥ 46,0 °C` oder DMD `≥ 58,0 °C`** |
| **Ausgewogen** *(Standard)* | `< 45,0 °C` → `20 % / 25 %` | `45,0 - 48,9 °C` → `30 % / 35 %` | **Laser `≥ 49,0 °C` oder DMD `≥ 60,0 °C`** |
| **Extra Leise** | `< 47,0 °C` → `20 % / 25 %` | `47,0 - 50,9 °C` → `25 % / 30 %` | **Laser `≥ 51,0 °C` oder DMD `≥ 60,0 °C`** |
| **Experte** *(Individuell)* | Frei (`≥ 20 % / 25 %`) | Optionale Mittel- & Standard-Stufe (einzeln überspringbar) | **Frei (fester Sicherheitsdeckel: max. `52,0 °C` Laser / `60 °C` DMD)** |
| **Sensorfehler / Standby / Herunterfahren / App AUS** | — | — | **Sofortige Übergabe an JMGO Original Auto/PID** |

- **Resonanz-Vermeidung:** **Kühl** und **Ausgewogen** überspringen den Bereich `24 % - 29 %` bewusst, da er bei manchen Iris Ultra leichte Gehäuse-/Bildvibrationen anregen kann. Wer eine Zwischenstufe (`25 % / 30 %`) möchte, wählt **Extra Leise** oder konfiguriert den **Experten-Modus**.
- **Hysterese (`1,5 °C` / `2,5 °C`):** Regelt erst wieder herunter, nachdem die Temperatur `1,5 °C` unter die jeweilige Schwelle (bzw. `2,5 °C` unter die Übergabe) gefallen ist.
- **Werksschutz bleibt unangetastet:** Selbst im **Experten-Modus** erfolgt die Übergabe spätestens bei `52,0 °C` Laser (deutlich vor JMGOs Hochtemperatur-Rampe `52,5 °C → 45 %` bis `55,5 °C → 95 %`), und die Hardware-Notabschaltung (`57 °C` Laser / `71 °C` DMD) bleibt jederzeit aktiv.

---

## Technischer Hintergrund (für Erfahrene und Entwickler)

### Wie die Ursache gefunden wurde
1. **Live-Diagnose per ADB:**
   - Auf einem ungerooteten Iris Ultra (`MT9689`, Android 14 / Google TV, Firmware `V1.1.51.4`) zeigte `/sys/class/jmgo_fan/duty` dauerhaft `30 35`, obwohl alle drei Laser-NTCs nur bei `36,3-38,1 °C` und der DMD bei `38-39 °C` lagen.
2. **Analyse der PID-Konfiguration:**
   - Der Middleware-Dienst `jmgomiddle-01` (`com.jmgo.hippo`) gibt seine aktive Projektor-Konfiguration über `dumpsys jmgomiddle-01 --config` aus.
   - In `V1.1.51.4` ist für den Iris Ultra (`hw_version = 8`) die PID-Konfiguration `FAN_PID_CONTROL_CONFIG` auf `{48, 30, 35, 45}` (`[Zieltemp, Min-Lüfter, Max-Lüfter, Umschalt-Temp]`) gesetzt - das Mindest-Level wurde also auf `30` (`30 % / 35 %` laut `FAN_CURVE`) angehoben.
   - Die leise Stufe `{20, 20, 25}` existiert in `FAN_CURVE` jedoch weiterhin, und Geschwister-Konfigurationen derselben `shillong`-Plattform nutzen `{46, 20, 35, 44.0}` (Minimum `20` → `20 % / 25 %`).
   - Auch die Konfiguration für den Iris Ultra Max (`hw_version = 7`, 4 Laser-Sensoren) nutzt dasselbe angehobene PID-Minimum `30` (`{50, 30, 35, 47.0}`), weshalb die App direkt alle 4 Laser-Sensoren unterstützt.

### Wie die App intern arbeitet
- **Kein Root, keine Systemänderungen:** `/system_ext` ist durch `dm-verity` (`enforcing`) und gelockten Bootloader (`oem.lock = 1`) geschützt; die App verändert keinerlei Systemdateien.
- **Standard-Android-Binder-IPC:** Die Projektor-Middleware stellt einen exportierten Android-Service bereit (`com.jmgo.hippo` / `action.jmgo.middleware.service`). `JmgoBridge.java` verbindet sich per normalem `Context.bindService()` und holt sich den DLP-Manager-Binder (`IJmGOSystemService` Transaktion `5` → `IJmGODlpManagerService`):
  - `getString(261)` - liest die Live-Temperaturen als JSON (`dmd_temperatures`, `laser1..4_temperatures`, `camera_temperatures`).
  - `getInt(112)` / `setInt(112, mode)` - liest/setzt den Lüftermodus (`0` = JMGO Auto/PID, `2` = PID pausieren für eigene Stufen).
  - `getIntArray(167)` / `setIntArray(167, [fan1, fan2])` - liest/setzt die PWM-Werte beider Lüfter (in der App nach unten sicher begrenzt auf mindestens `20 % / 25 %`).
- **Sicherer Dienst-Lebenszyklus:** `FanControlService` läuft als `specialUse`-Foreground-Service, reagiert auf `ACTION_SCREEN_OFF` sowie `ACTION_SHUTDOWN` und ruft bei Standby, Sensorfehler, Übertemperatur oder `onDestroy()` immer `setInt(112, 0)` auf.
- **Direkt-Updater & Remote-Hinweise (`GitHubClient.java`):**
  - Beim Start (sowie per Button) prüft die App `https://api.github.com/repos/Mekrip/Iris-QuietFan/releases/latest` (nur HTTPS, Downloads auf GitHub-Hosts beschränkt) und übergibt die geladene APK über einen minimalen Read-Only-`ContentProvider` (`ApkFileProvider.java`) direkt an den Android-Paketinstaller.
  - Zusätzlich liest die App [`announcements.json`](../announcements.json) aus dem `main`-Branch. Über diese Datei lassen sich mehrsprachige Hinweise (`"type": "info"`, `"warning"` oder `"alert"`) direkt auf GitHub veröffentlichen (`"active": true` und neue `"id"`), ohne eine neue APK zu bauen. Nutzer können jede Nachricht per Klick dauerhaft ausblenden.
  - Es werden keinerlei Telemetrie-, Analyse- oder Nutzerdaten gesendet - lediglich schreibgeschützte GET-Abfragen an GitHub.

> **Hinweis:** Ein zukünftiges offizielles JMGO-Update könnte entweder die leise `20 % / 25 %`-Stufe wieder direkt einführen (dann wird diese App überflüssig) - oder den Zugriff auf `action.jmgo.middleware.service` einschränken (dann zeigt die App einfach "Nicht verbunden" und die Original-Steuerung läuft normal weiter).

---

## Selbst bauen (Build from Source)

Das Projekt benötigt **kein Gradle** und keine externen Abhängigkeiten - es baut mit den Standard-Android-SDK-Tools in ca. 3 Sekunden.

### Voraussetzungen
- **JDK 11+** (`javac` und `keytool` - Android Studios integriertes JBR wird automatisch erkannt)
- **Android SDK** mit:
  - `build-tools` (z. B. `34.0.0` - `36.1.0`)
  - `platforms/android-34` (oder neuer)

### Windows (PowerShell)
```powershell
.\build.ps1
```
Ausgabe: `.\build\IrisQuietFan-v<version>.apk`

### Linux / macOS
```bash
chmod +x build.sh
./build.sh
```
Ausgabe: `./build/IrisQuietFan-v<version>.apk`

### Optional: Eigener Release-Keystore
Standardmäßig erzeugen die Build-Skripte einen anonymen lokalen `debug.keystore` (in `.gitignore` ausgeschlossen). Für einen eigenen Signaturschlüssel setze einfach vor dem Build folgende Umgebungsvariablen:
- `KEYSTORE_PATH`
- `KEYSTORE_PASS`
- `KEY_ALIAS`
- `KEY_PASS`

---

## Lizenz

Veröffentlicht unter der [MIT-Lizenz](../LICENSE).
