# Iris QuietFan

[English](../README.md) | [Deutsch](README.de.md) | **Français** | [Español](README.es.md) | [Türkçe](README.tr.md) | [中文](README.zh.md)

Une application open-source indépendante pour Android TV / Google TV qui rétablit une régulation silencieuse et thermiquement surveillée des ventilateurs (`20 % / 25 %`) sur le **JMGO Iris Ultra** après que le firmware `V1.1.51.4` a relevé le seuil minimal à `30 % / 35 %` - **sans root, sans déverrouillage du bootloader et sans PC requis après l'installation**.

> [!WARNING]
> **Avertissement & sécurité thermique**
> - Ce projet est une **initiative communautaire non officielle et indépendante** : il n'est **ni affilié, ni approuvé, ni pris en charge** par JMGO (Shenzhen Holatek Co., Ltd.).
> - Bien que cette application ne **roote pas** le projecteur et ne modifie aucun fichier système ou firmware, modifier le comportement des ventilateurs sur un projecteur laser puissant comporte des risques thermiques et **peut annuler la garantie constructeur** en cas de dommage matériel.
> - **Utilisation entièrement à vos propres risques.** Vous pouvez rendre 100 % du contrôle au mode Auto/PID d'origine à tout moment en un clic ou en désinstallant l'application.

---

## Table des matières

- [Pourquoi cette application existe](#pourquoi-cette-application-existe)
- [Compatibilité](#compatibilité)
- [Démarrage rapide (pour tous les utilisateurs)](#démarrage-rapide-pour-tous-les-utilisateurs)
- [Courbe de sécurité thermique](#courbe-de-sécurité-thermique)
- [Détails techniques (utilisateurs avancés et développeurs)](#détails-techniques-utilisateurs-avancés-et-développeurs)
- [Compiler depuis les sources](#compiler-depuis-les-sources)
- [Licence](#licence)

---

## Pourquoi cette application existe

Avec la mise à jour `V1.1.51.4`, la vitesse minimale des ventilateurs du JMGO Iris Ultra a été relevée de `20 % / 25 %` à `30 % / 35 %`, rendant les ventilateurs nettement audibles même lorsque les diodes laser restent fraîches (`~36-39 °C`, soit environ 10 °C sous la température cible PID de `48 °C`).

**Iris QuietFan** s'exécute directement sur le projecteur en tant qu'application Google TV légère avec surveillance thermique en arrière-plan :
- Rétablit le niveau silencieux d'origine **`20 % / 25 %`** tant que les températures sont basses.
- Augmente progressivement la vitesse lorsque la température monte (avec une hystérésis de `1,5 °C` pour éviter les oscillations).
- **Rend automatiquement le contrôle total au mode Auto/PID d'origine de JMGO** dès que la température laser atteint `≥ 49,0 °C`, la puce DMD `≥ 60,0 °C`, en cas d'erreur capteur, de mise en veille ou lorsque vous désactivez l'application.
- Laisse les sécurités d'usine (`52,5 °C → 45 %` jusqu'à `55,5 °C → 95 %`, ainsi que la coupure d'urgence à `57 °C` laser / `71 °C` DMD) totalement intactes.

---

## Compatibilité

| Modèle | Plateforme / Firmware | Statut |
|---|---|---|
| **JMGO Iris Ultra** (`KD21AN`) | Android 14 / Google TV, `V1.1.51.4` | **Testé et confirmé** |
| **JMGO Iris Ultra Max** (`KD11AX`) | Android 14 / Google TV, `V1.1.51.4` | **Très probablement compatible** *(non testé - partage la même plateforme `shillong`, le même plancher PID `30/35 %` et le même service middleware ; l'application surveille automatiquement les configurations à 3 ou 4 capteurs laser)* |

> Si vous testez **Iris QuietFan** sur un **Iris Ultra Max** ou une autre version de firmware, n'hésitez pas à partager votre retour via une Issue ou Discussion !

---

## Démarrage rapide (pour tous les utilisateurs)

### 1. Télécharger l'APK
Téléchargez le dernier fichier `IrisQuietFan.apk` depuis la section **Releases** de ce dépôt (ou compilez-le vous-même grâce au guide développeur ci-dessous).

### 2. Installer l'APK sur le projecteur

#### Option A : Par clé USB (le plus simple - aucune appli supplémentaire requise)
1. Copiez `IrisQuietFan.apk` sur une clé USB et branchez-la sur le port USB du projecteur.
2. Sur Google TV, ouvrez l'application JMGO préinstallée **Gestion des fichiers**.
3. Ouvrez votre clé USB, sélectionnez `IrisQuietFan.apk` et confirmez **Installer**.

#### Option B : Sans fil depuis votre smartphone
1. Installez **Send Files to TV** (Play Store) sur votre téléphone et sur le projecteur.
2. Envoyez `IrisQuietFan.apk` du téléphone vers le projecteur.
3. Ouvrez le fichier reçu sur le projecteur et confirmez **Installer**.

#### Option C : Par ADB depuis un ordinateur
```bash
adb connect <IP_PROJECTEUR>:<PORT>
adb install -r IrisQuietFan.apk
# Optionnel : empêcher le mode Doze d'Android de mettre en pause la surveillance
adb shell dumpsys deviceidle whitelist +org.irisquietfan.app
```

### 3. Utilisation avec la télécommande JMGO
1. Ouvrez **Iris QuietFan** depuis la liste des applications Google TV. Au premier lancement, lisez et confirmez l'**avertissement important** (vous pouvez changer la langue directement sur cet écran si besoin).
2. Vérifiez l'indicateur en haut à droite : **● Connecté au service système** doit apparaître, suivi des températures en direct (**Laser Max**, **Puce DMD**, **Ventil. 1 / 2**).
3. Appuyez sur **ACTIVER le mode silencieux (20% / 25%)** :
   - Les deux ventilateurs descendent immédiatement à `20 % / 25 %` (tant que le projecteur est frais).
   - Vous pouvez ensuite quitter l'application (touche Accueil) et utiliser Netflix, YouTube ou HDMI normalement : le service de surveillance reste actif en arrière-plan.
4. **Options et fonctionnalités supplémentaires :**
   - **Profils thermiques et mode Expert :** Choisissez entre **Frais**, **Équilibré (par défaut)**, **Ultra Silencieux** ou **Expert** (seuils et vitesses personnalisés, avec paliers intermédiaires activables/désactivables). Tous les profils prédéfinis démarrent silencieusement à `20 % / 25 %`.
   - **Démarrage auto à l'allumage :** Choisissez **Désactivé**, **Immédiat**, **15 s**, **30 s** ou **60 s de délai** (pendant le délai, le mode Auto d'origine reste actif pour évacuer la chaleur initiale).
   - **Refroidissement rapide (Fast Cooling) et test des ventilateurs :** Lancez **Fast Cooling** (`90 % / 90 %` pendant **3 minutes**, annulable à tout moment) pour refroidir rapidement le projecteur, ou testez **Ventil. 1**, **Ventil. 2** ou **les deux** à `75 %` pendant 5 secondes.
   - **Menu de langue (avec drapeaux) :** Utilise par défaut la langue du système (`Français`, `English`, `Deutsch`, `Español`, `Türkçe`, `中文` ; `English` par défaut sinon) et se change facilement via le sélecteur à drapeaux.
   - **Vérifier les mises à jour (mise à jour directe) :** Vérifie automatiquement au démarrage (ou manuellement via le bouton) les dernières versions sur GitHub (`Mekrip/Iris-QuietFan`). Si une mise à jour est disponible, une bannière bleue permet de télécharger et d'installer l'APK directement depuis le projecteur (Android demandera une fois d'autoriser *« Installer des applis inconnues »*).
5. **Revenir à 100 % au mode d'origine :**
   - Cliquez à tout moment sur **DÉSACTIVER & rendre le contrôle au système d'origine** : le service s'arrête et le mode Auto/PID d'origine reprend immédiatement la main.
   - Désinstaller l'application ne laisse aucune modification sur le projecteur.

---

## Courbe de sécurité thermique

Le service d'arrière-plan interroge toutes les **3 secondes** les capteurs NTC laser (`L1-L3`, plus `L4` si présent) et le capteur DMD. Tous les profils démarrent à `20 % / 25 %` :

| Profil | Palier silencieux | Palier intermédiaire / standard | Bascule vers Auto/PID d'origine |
|---|---|---|---|
| **Frais** | `< 43,0 °C` → `20 % / 25 %` | `43,0 - 45,9 °C` → `30 % / 35 %` | **Laser `≥ 46,0 °C` ou DMD `≥ 58,0 °C`** |
| **Équilibré** *(Défaut)* | `< 45,0 °C` → `20 % / 25 %` | `45,0 - 48,9 °C` → `30 % / 35 %` | **Laser `≥ 49,0 °C` ou DMD `≥ 60,0 °C`** |
| **Ultra Silencieux** | `< 47,0 °C` → `20 % / 25 %` | `47,0 - 50,9 °C` → `25 % / 30 %` | **Laser `≥ 51,0 °C` ou DMD `≥ 60,0 °C`** |
| **Expert** *(Personnalisé)* | Libre (`≥ 20 % / 25 %`) | Paliers optionnels (chacun activable/ignoré) | **Libre (plafond strict : `≤ 52,0 °C` laser / `60 °C` DMD)** |
| **Erreur capteur / Veille / Extinction / App DÉSACTIVÉE** | — | — | **Bascule immédiate vers Auto/PID d'origine** |

- **Évitement de résonance :** Les profils **Frais** et **Équilibré** ignorent la plage `24 % - 29 %` (pouvant provoquer de légères vibrations sur certains Iris Ultra). Le palier `25 % / 30 %` reste disponible via **Ultra Silencieux** ou **Expert**.
- **Hystérésis (`1,5 °C` / `2,5 °C`) :** Évite les oscillations rapides autour des seuils.
- **Protection d'usine intacte :** Même en mode **Expert**, la bascule est plafonnée à `52,0 °C` laser (avant la rampe d'usine `52,5 °C → 45 %` jusqu'à `55,5 °C → 95 %`), et la coupure d'urgence (`57 °C` laser / `71 °C` DMD) reste toujours active.

---

## Détails techniques (utilisateurs avancés et développeurs)

### Comment la cause a été identifiée
1. **Diagnostic en direct via ADB :**
   - Sur un Iris Ultra d'origine non rooté (`MT9689`, Android 14 / Google TV, firmware `V1.1.51.4`), `/sys/class/jmgo_fan/duty` affichait constamment `30 35`, alors que les trois capteurs laser étaient à `36,3-38,1 °C` et la puce DMD à `38-39 °C`.
2. **Analyse de la configuration PID :**
   - Le service middleware `jmgomiddle-01` (`com.jmgo.hippo`) expose sa configuration active via `dumpsys jmgomiddle-01 --config`.
   - Dans `V1.1.51.4` pour l'Iris Ultra (`hw_version = 8`), `FAN_PID_CONTROL_CONFIG` est défini à `{48, 30, 35, 45}` (`[tempCible, minVentil, maxVentil, tempBascule]`), bloquant le plancher PID au niveau `30` (`30 % / 35 %` via `FAN_CURVE`).
   - Pourtant, le palier silencieux `{20, 20, 25}` existe toujours dans `FAN_CURVE`, et les configurations sœurs de la plateforme `shillong` utilisent `{46, 20, 35, 44.0}` (plancher `20` → `20 % / 25 %`).
   - De même, la configuration de l'Iris Ultra Max (`hw_version = 7`, 4 capteurs laser) utilise le même plancher relevé à `30` (`{50, 30, 35, 47.0}`), raison pour laquelle l'application gère automatiquement 4 capteurs laser.

### Fonctionnement interne de l'application
- **Sans root ni modification système :** `/system_ext` est protégé par `dm-verity` (`enforcing`) et un bootloader verrouillé (`oem.lock = 1`). L'application ne modifie aucune partition système.
- **IPC Binder Android standard :** Le middleware du projecteur expose un service exporté (`com.jmgo.hippo` / `action.jmgo.middleware.service`). `JmgoBridge.java` s'y lie via `Context.bindService()` standard et récupère le Binder du gestionnaire DLP (`IJmGOSystemService` transaction `5` → `IJmGODlpManagerService`) :
  - `getString(261)` - lit les températures en direct au format JSON (`dmd_temperatures`, `laser1..4_temperatures`, `camera_temperatures`).
  - `getInt(112)` / `setInt(112, mode)` - lit/définit le mode ventilateur (`0` = Auto/PID d'origine, `2` = pause du PID pour consigne personnalisée).
  - `getIntArray(167)` / `setIntArray(167, [fan1, fan2])` - lit/définit le rapport cyclique PWM des deux ventilateurs (borné dans l'application à un minimum sûr de `20 % / 25 %`).
- **Cycle de vie sécurisé :** `FanControlService` tourne en tant que service de premier plan `specialUse`, écoute `ACTION_SCREEN_OFF` et `ACTION_SHUTDOWN`, et appelle systématiquement `setInt(112, 0)` lors de la mise en veille, d'une erreur capteur, d'un dépassement de seuil ou de `onDestroy()`.
- **Mise à jour directe et annonces distantes (`GitHubClient.java`) :**
  - Au démarrage (ou manuellement), l'application consulte `https://api.github.com/repos/Mekrip/Iris-QuietFan/releases/latest` (HTTPS uniquement, téléchargements limités aux domaines GitHub) et transmet l'APK téléchargé à l'installeur Android via un `ContentProvider` minimal en lecture seule (`ApkFileProvider.java`).
  - Elle lit également [`announcements.json`](../announcements.json) sur la branche `main` : modifier ce fichier sur GitHub (`"active": true` et nouvel `"id"`) suffit pour afficher une bannière multilingue (`"info"`, `"warning"` ou `"alert"`) dans l'application, que l'utilisateur peut masquer définitivement.
  - Aucune télémétrie ni donnée personnelle n'est envoyée : uniquement des requêtes GET en lecture seule vers GitHub.

> **Remarque :** Une future mise à jour officielle de JMGO pourrait soit rétablir nativement le palier silencieux `20 % / 25 %` (rendant cette application inutile), soit restreindre l'accès au service `action.jmgo.middleware.service` (auquel cas l'application affichera simplement « Non connecté » et le mode Auto d'origine continuera de fonctionner normalement).

---

## Compiler depuis les sources

Ce projet ne dépend **d'aucun Gradle ni d'aucune bibliothèque tierce** et se compile en ~3 secondes avec les outils standard du SDK Android.

### Prérequis
- **JDK 11+** (`javac` et `keytool` - le JBR intégré d'Android Studio est détecté automatiquement)
- **Android SDK** avec :
  - `build-tools` (par ex. `34.0.0` - `36.1.0`)
  - `platforms/android-34` (ou plus récent)

### Windows (PowerShell)
```powershell
.\build.ps1
```
Sortie : `.\build\IrisQuietFan-v<version>.apk`

### Linux / macOS
```bash
chmod +x build.sh
./build.sh
```
Sortie : `./build/IrisQuietFan-v<version>.apk`

### Optionnel : Keystore de signature personnalisé
Par défaut, les scripts génèrent un fichier `debug.keystore` anonyme en local (exclu par `.gitignore`). Pour signer avec votre propre clé de publication, définissez ces variables d'environnement avant le build :
- `KEYSTORE_PATH`
- `KEYSTORE_PASS`
- `KEY_ALIAS`
- `KEY_PASS`

---

## Licence

Distribué sous [licence MIT](../LICENSE).
