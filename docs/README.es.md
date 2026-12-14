# Iris QuietFan

[English](../README.md) | [Deutsch](README.de.md) | [Français](README.fr.md) | **Español** | [Türkçe](README.tr.md) | [中文](README.zh.md)

Una aplicación open-source independiente para Android TV / Google TV que restablece el control silencioso y térmicamente supervisado de los ventiladores (`20 % / 25 %`) en el **JMGO Iris Ultra** después de que el firmware `V1.1.51.4` elevara el mínimo en reposo a `30 % / 35 %` - **sin root, sin desbloquear el bootloader y sin necesidad de PC tras la instalación**.

> [!WARNING]
> **Aviso legal y seguridad térmica**
> - Este es un **proyecto comunitario no oficial e independiente**, sin ninguna afiliación, respaldo ni soporte por parte de JMGO (Shenzhen Holatek Co., Ltd.).
> - Aunque esta aplicación **no hace root** ni modifica ningún archivo del sistema o firmware, alterar la refrigeración de un proyector láser potente conlleva riesgos térmicos y **puede anular la garantía del fabricante** en caso de avería de hardware.
> - **Uso completamente bajo tu propia responsabilidad.** Puedes devolver el 100 % del control al modo Auto/PID nativo de JMGO en cualquier momento con un solo clic o desinstalando la aplicación.

---

## Índice

- [Por qué existe esta aplicación](#por-qué-existe-esta-aplicación)
- [Compatibilidad](#compatibilidad)
- [Inicio rápido (para cualquier usuario)](#inicio-rápido-para-cualquier-usuario)
- [Curva de seguridad térmica](#curva-de-seguridad-térmica)
- [Detalles técnicos (para usuarios avanzados y desarrolladores)](#detalles-técnicos-para-usuarios-avanzados-y-desarrolladores)
- [Compilar desde el código fuente](#compilar-desde-el-código-fuente)
- [Licencia](#licencia)

---

## Por qué existe esta aplicación

Con la actualización de firmware `V1.1.51.4`, la velocidad mínima de los ventiladores en el JMGO Iris Ultra subió de `20 % / 25 %` a `30 % / 35 %`, dejando los ventiladores claramente audibles incluso cuando los diodos láser trabajan fríos (`~36-39 °C`, unos 10 °C por debajo de la temperatura objetivo PID de `48 °C`).

**Iris QuietFan** se ejecuta directamente en el proyector como una aplicación ligera de Google TV con monitorización térmica en segundo plano:
- Restablece el nivel silencioso original de **`20 % / 25 %`** mientras las temperaturas son bajas.
- Sube la velocidad al aumentar la temperatura (con `1,5 °C` de histéresis para evitar oscilaciones).
- **Devuelve automáticamente el control total al Auto/PID original de JMGO** siempre que el láser alcance `≥ 49,0 °C`, el DMD llegue a `≥ 60,0 °C`, falle la lectura de un sensor, el proyector entre en reposo o apagues la aplicación.
- Deja intactas las protecciones de fábrica contra sobrecalentamiento (`52,5 °C → 45 %` hasta `55,5 °C → 95 %`, además del corte de emergencia a `57 °C` en láser / `71 °C` en DMD).

---

## Compatibilidad

| Modelo | Plataforma / Firmware | Estado |
|---|---|---|
| **JMGO Iris Ultra** (`KD21AN`) | Android 14 / Google TV, `V1.1.51.4` | **Probado y confirmado** |
| **JMGO Iris Ultra Max** (`KD11AX`) | Android 14 / Google TV, `V1.1.51.4` | **Muy probablemente compatible** *(sin probar - comparte la misma plataforma `shillong`, el mismo suelo PID de `30/35 %` y el mismo servicio middleware; la app supervisa automáticamente tanto 3 como 4 sensores láser)* |

> Si pruebas **Iris QuietFan** en un **Iris Ultra Max** u otra versión de firmware, abre una Issue o Discussion para compartir tus resultados.

---

## Inicio rápido (para cualquier usuario)

### 1. Descargar el APK
Descarga el archivo `IrisQuietFan.apk` más reciente desde la página **Releases** de este repositorio (o compílalo tú mismo siguiendo la guía para desarrolladores más abajo).

### 2. Instalar el APK en el proyector

#### Opción A: Por memoria USB (la más sencilla - sin apps adicionales)
1. Copia `IrisQuietFan.apk` en una memoria USB y conéctala al puerto USB del proyector.
2. En Google TV, abre la app preinstalada de JMGO **Gestión de archivos**.
3. Accede a tu memoria USB, selecciona `IrisQuietFan.apk` y confirma **Instalar**.

#### Opción B: Sin cables desde el teléfono
1. Instala **Send Files to TV** (desde Google Play Store) tanto en tu teléfono como en el proyector.
2. Envía `IrisQuietFan.apk` del teléfono al proyector.
3. Abre el archivo recibido en el proyector y confirma **Instalar**.

#### Opción C: Por ADB desde un ordenador
```bash
adb connect <IP_PROYECTOR>:<PUERTO>
adb install -r IrisQuietFan.apk
# Opcional: evitar que Android Doze pause la supervisión en segundo plano
adb shell dumpsys deviceidle whitelist +org.irisquietfan.app
```

### 3. Uso con el mando a distancia de JMGO
1. Abre **Iris QuietFan** desde la lista de aplicaciones de Google TV. En el primer inicio, lee y acepta los **avisos importantes** (puedes cambiar el idioma directamente en esa pantalla si lo necesitas).
2. Comprueba el indicador superior derecho: debe mostrar **● Conectado al servicio del sistema** y las temperaturas en directo (**Láser Máx.**, **Chip DMD**, **Ventil. 1 / 2**).
3. Pulsa **ACTIVAR control silencioso (20% / 25%)**:
   - Ambos ventiladores bajan suavemente a `20 % / 25 %` (si el proyector está fresco).
   - Ya puedes pulsar **Inicio** y usar Netflix, YouTube o HDMI con normalidad: el monitor térmico sigue activo en segundo plano.
4. **Opciones y funciones adicionales:**
   - **Inicio automático:** Reanuda automáticamente el modo silencioso tras un reinicio (solo si estaba activado antes de apagarlo).
   - **Idioma:** Usa por defecto el idioma del sistema (`Español`, `English`, `Deutsch`, `Français`, `Türkçe`, `中文`; inglés si no está disponible) y puede cambiarse en cualquier momento dentro de la app.
   - **Buscar actualizaciones (actualizador directo):** Comprueba automáticamente al iniciar (o manualmente con el botón) las versiones en GitHub (`Mekrip/Iris-QuietFan`). Cuando hay una versión nueva, aparece un banner azul que descarga e instala el APK directamente en el proyector (Android pedirá una sola vez el permiso *«Instalar aplicaciones desconocidas»*).
   - **Prueba individual de ventiladores:** Acelera **Ventil. 1**, **Ventil. 2** o **ambos** al `75 %` durante 5 segundos (el otro ventilador sigue girando con seguridad) para comprobar ruidos o rodamientos, y restaura el modo anterior automáticamente.
5. **Volver al 100 % al control original:**
   - Pulsa **DESACTIVAR y devolver el control al modo Auto original** en cualquier momento: el servicio se detiene y el sistema nativo de JMGO toma el control al instante.
   - Desinstalar la aplicación tampoco deja ninguna modificación en el proyector.

---

## Curva de seguridad térmica

El servicio en segundo plano lee cada **3 segundos** los sensores NTC láser internos (`L1-L3`, más `L4` si existe) y el sensor DMD:

| Condición | Objetivo Ventil. 1 / 2 | Controlador activo |
|---|---|---|
| Láser `< 45,0 °C` **y** DMD `< 55,0 °C` | `20 % / 25 %` *(Silencioso)* | Iris QuietFan |
| Láser `45,0 - 48,9 °C` **o** DMD `55,0 - 59,9 °C` | `30 % / 35 %` *(Estándar)* | Iris QuietFan |
| **Láser `≥ 49,0 °C` o DMD `≥ 60,0 °C`** | **Auto/PID original (`30 % → 95 %`)** | **JMGO Nativo** |
| **Error de sensor / Reposo / Apagado / App DESACTIVADA** | **Auto/PID original** | **JMGO Nativo** |

- **Evitación de resonancias:** El rango intermedio `24 % - 29 %` se omite intencionadamente porque esas velocidades pueden provocar ligeras vibraciones del chasis/imagen en el Iris Ultra.
- **Histéresis (`1,5 °C` / `2,5 °C`):** Vuelve de `30 % / 35 %` a `20 % / 25 %` a `≤ 43,5 °C` en láser (`≤ 53,0 °C` en DMD), y desde Auto original a `≤ 46,5 °C` en láser (`≤ 56,0 °C` en DMD) para evitar cambios constantes.
- **Protección de fábrica siempre activa:** El traspaso al Auto/PID original ocurre mucho antes de la rampa térmica alta de JMGO (`52,5 °C → 45 %`, `53,5 °C → 55 %`, `54,5 °C → 70 %`, `55,5 °C → 95 %`), y el corte de emergencia por hardware (`57,0 °C` láser / `71,0 °C` DMD) permanece siempre activo.

---

## Detalles técnicos (para usuarios avanzados y desarrolladores)

### Cómo se identificó la causa
1. **Telemetría en directo y sysfs:**
   - Mediante inspección estándar ADB en un Iris Ultra de serie sin root (`MT9689`, Android 14 / Google TV, `V1.1.51.4`), `/sys/class/jmgo_fan/duty` marcaba continuamente `30 35` aunque los tres sensores láser estaban en `36,3-38,1 °C` y el DMD en `38-39 °C`.
2. **Análisis de la configuración PID:**
   - El servicio middleware (`jmgomiddle-01`, alojado en `com.jmgo.hippo`) expone su configuración activa mediante `dumpsys jmgomiddle-01 --config`.
   - En `V1.1.51.4` para el Iris Ultra (`hw_version = 8`), `FAN_PID_CONTROL_CONFIG` está definido como `{48, 30, 35, 45}` (`[tempObjetivo, minVentil, maxVentil, tempCambio]`), fijando el mínimo PID en `30` (`30 % / 35 %` según `FAN_CURVE`).
   - En cambio, `FAN_CURVE` sigue incluyendo el escalón silencioso `{20, 20, 25}`, y configuraciones hermanas de la plataforma `shillong` usan `{46, 20, 35, 44.0}` (mínimo `20` → `20 % / 25 %`).
   - Del mismo modo, la configuración del Iris Ultra Max (`hw_version = 7`, 4 sensores láser) también eleva el mínimo a `30` (`{50, 30, 35, 47.0}`), motivo por el cual la app soporta 4 canales láser de serie.

### Cómo funciona Iris QuietFan internamente
- **Sin root ni cambios en el sistema:** `/system_ext` está protegido por `dm-verity` (`enforcing`) y bootloader bloqueado (`oem.lock = 1`). La app nunca modifica particiones del sistema.
- **Binder IPC estándar de Android:** El middleware del proyector expone un servicio exportado (`com.jmgo.hippo` / `action.jmgo.middleware.service`). `JmgoBridge.java` se enlaza con `Context.bindService()` estándar y obtiene el Binder del gestor DLP (`IJmGOSystemService` transacción `5` → `IJmGODlpManagerService`):
  - `getString(261)` - lee la telemetría JSON en directo (`dmd_temperatures`, `laser1..4_temperatures`, `camera_temperatures`).
  - `getInt(112)` / `setInt(112, mode)` - lee/establece el modo del ventilador (`0` = Auto/PID nativo de JMGO, `2` = pausa el PID para valor personalizado).
  - `getIntArray(167)` / `setIntArray(167, [fan1, fan2])` - lee/escribe el ciclo de trabajo PWM de ambos ventiladores (limitado en la app a mínimos seguros de `20 % / 25 %`).
- **Ciclo de vida seguro:** `FanControlService` se ejecuta como servicio en primer plano `specialUse`, escucha `ACTION_SCREEN_OFF` y `ACTION_SHUTDOWN`, y llama siempre a `setInt(112, 0)` en reposo, ante error de sensor, exceso de temperatura o `onDestroy()`.
- **Actualizador y avisos remotos (`GitHubClient.java`):**
  - Al iniciar (y al comprobar manualmente), la app consulta `https://api.github.com/repos/Mekrip/Iris-QuietFan/releases/latest` (solo HTTPS, descargas limitadas a dominios de GitHub) y entrega el APK descargado al instalador de Android mediante un `ContentProvider` mínimo de solo lectura (`ApkFileProvider.java`).
  - También lee [`announcements.json`](../announcements.json) de la rama `main`: editar ese archivo en GitHub (`"active": true` y actualizar `"id"`) muestra un aviso multilingüe (`"info"`, `"warning"` o `"alert"`) dentro de la app, que el usuario puede ocultar definitivamente.
  - No se envía telemetría ni datos personales: únicamente solicitudes GET de solo lectura a GitHub.

> **Nota:** Una futura actualización oficial de JMGO podría restaurar el nivel silencioso `20 % / 25 %` de forma nativa (haciendo innecesaria esta app) o restringir el acceso a `action.jmgo.middleware.service` (en cuyo caso la app mostrará «No conectado» y el modo Auto original seguirá funcionando con normalidad).

---

## Compilar desde el código fuente

Este proyecto tiene **cero dependencias de Gradle o de terceros** y compila en ~3 segundos con las herramientas estándar del Android SDK.

### Requisitos previos
- **JDK 11+** (`javac` y `keytool` - el JBR incluido con Android Studio se detecta automáticamente)
- **Android SDK** con:
  - `build-tools` (p. ej. `34.0.0` - `36.1.0`)
  - `platforms/android-34` (o posterior)

### Windows (PowerShell)
```powershell
.\build.ps1
```
Salida: `.\build\IrisQuietFan-v<version>.apk`

### Linux / macOS
```bash
chmod +x build.sh
./build.sh
```
Salida: `./build/IrisQuietFan-v<version>.apk`

### Opcional: Keystore de firma propio
Por defecto, los scripts generan un `debug.keystore` local anónimo (excluido en `.gitignore`). Para firmar con tu propio keystore de publicación, define estas variables de entorno antes de compilar:
- `KEYSTORE_PATH`
- `KEYSTORE_PASS`
- `KEY_ALIAS`
- `KEY_PASS`

---

## Licencia

Publicado bajo la [Licencia MIT](../LICENSE).
