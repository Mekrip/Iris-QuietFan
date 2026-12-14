# Iris QuietFan

[English](../README.md) | [Deutsch](README.de.md) | [Français](README.fr.md) | [Español](README.es.md) | **Türkçe** | [中文](README.zh.md)

`V1.1.51.4` yazılım güncellemesi minimum fan hızını `30% / 35%` seviyesine çıkardıktan sonra **JMGO Iris Ultra** projektöründe fısıltı sessizliğinde, sıcaklık kontrollü fan yönetimini (`20% / 25%`) geri kazandıran bağımsız, açık kaynaklı Android TV / Google TV uygulaması - **root gerekmez, bootloader kilidi açılmaz ve kurulum sonrası bilgisayar gerekmez**.

> [!WARNING]
> **Sorumluluk Reddi ve Termal Güvenlik Uyarısı**
> - Bu uygulama **resmi olmayan, bağımsız bir topluluk projesidir** ve JMGO (Shenzhen Holatek Co., Ltd.) ile hiçbir bağlantısı, onayı veya desteği yoktur.
> - Uygulama projektörü **rootlamaz** ve hiçbir sistem/firmware dosyasını değiştirmez; ancak yüksek güçlü bir lazer projektörde soğutma fanı davranışını değiştirmek termal riskler taşır ve donanım arızası durumunda **üretici garantisini geçersiz kılabilir**.
> - **Kullanım tamamen kendi sorumluluğunuzdadır.** İstediğiniz zaman tek bir tıklamayla veya uygulamayı kaldırarak kontrolü %100 JMGO'nun kendi Auto/PID sistemine devredebilirsiniz.

---

## İçindekiler

- [Bu uygulama neden var](#bu-uygulama-neden-var)
- [Uyumluluk](#uyumluluk)
- [Hızlı başlangıç (yeni başlayanlar için)](#hızlı-başlangıç-yeni-başlayanlar-için)
- [Termal güvenlik eğrisi](#termal-güvenlik-eğrisi)
- [Teknik detaylar (deneyimli kullanıcılar ve geliştiriciler için)](#teknik-detaylar-deneyimli-kullanıcılar-ve-geliştiriciler-için)
- [Kaynak koddan derleme](#kaynak-koddan-derleme)
- [Lisans](#lisans)

---

## Bu uygulama neden var

`V1.1.51.4` firmware güncellemesiyle JMGO Iris Ultra'nın minimum fan hızı `20% / 25%` seviyesinden `30% / 35%` seviyesine yükseltildi. Bu nedenle lazer diyotları serin çalışırken bile (`~36-39 °C`, yani `48 °C` PID hedef sıcaklığının yaklaşık 10 °C altında) fanlar belirgin şekilde duyulur hale geldi.

**Iris QuietFan**, arka planda sıcaklık takibi yapan hafif bir Google TV uygulaması olarak doğrudan projektör üzerinde çalışır:
- Sıcaklıklar düşükken orijinal sessiz **`20% / 25%`** seviyesini geri getirir.
- Sıcaklık arttıkça fan hızını kademeli olarak yükseltir (sürekli devir değişimini önlemek için `1,5 °C` histerezis ile).
- Lazer sıcaklığı `≥ 49,0 °C` veya DMD `≥ 60,0 °C` olduğunda, sensör okuma hatası oluştuğunda, projektör bekleme moduna geçtiğinde ya da uygulamayı kapattığınızda **kontrolü otomatik olarak JMGO'nun orijinal Auto/PID sistemine devreder**.
- Fabrika aşırı ısınma korumalarına (`52,5 °C → 45%`, `55,5 °C → 95%` ve `57 °C` lazer / `71 °C` DMD acil kapatma) kesinlikle dokunmaz.

---

## Uyumluluk

| Model | Platform / Firmware | Durum |
|---|---|---|
| **JMGO Iris Ultra** (`KD21AN`) | Android 14 / Google TV, `V1.1.51.4` | **Test edildi ve doğrulandı** |
| **JMGO Iris Ultra Max** (`KD11AX`) | Android 14 / Google TV, `V1.1.51.4` | **Büyük olasılıkla uyumlu** *(henüz test edilmedi - aynı `shillong` platformunu, aynı `30/35%` PID tabanını ve aynı middleware servisini paylaşır; uygulama hem 3 hem 4 lazer sensörünü otomatik izler)* |

> **Iris QuietFan** uygulamasını **Iris Ultra Max** veya başka bir firmware sürümünde test ederseniz lütfen bir Issue veya Discussion açarak sonucu paylaşın!

---

## Hızlı başlangıç (yeni başlayanlar için)

### 1. APK dosyasını indirin
Bu deponun **Releases** sayfasından en güncel `IrisQuietFan.apk` dosyasını indirin (veya aşağıdaki geliştirici rehberiyle kendiniz derleyin).

### 2. APK dosyasını projektöre kurun

#### Yöntem A: USB Bellek ile (En kolay - ekstra uygulama gerekmez)
1. `IrisQuietFan.apk` dosyasını bir USB belleğe kopyalayın ve projektörün USB portuna takın.
2. Google TV'de JMGO'nun önceden yüklü gelen **File Management** (dosya yöneticisi) uygulamasını açın.
3. USB belleğinize girin, `IrisQuietFan.apk` dosyasını seçin ve **Yükle** seçeneğini onaylayın.

#### Yöntem B: Telefondan kablosuz olarak
1. Hem telefonunuza hem de projektöre (Play Store üzerinden) **Send Files to TV** uygulamasını kurun.
2. `IrisQuietFan.apk` dosyasını telefonunuzdan projektöre gönderin.
3. Projektörde gelen dosyayı açın ve **Yükle** seçeneğini onaylayın.

#### Yöntem C: Bilgisayardan ADB ile
```bash
adb connect <PROJEKTOR_IP>:<PORT>
adb install -r IrisQuietFan.apk
# İsteğe bağlı: Android Doze modunun arka plan izlemeyi duraklatmasını önleyin
adb shell dumpsys deviceidle whitelist +org.irisquietfan.app
```

### 3. JMGO kumandası ile kullanım
1. Google TV uygulama listesinden **Iris QuietFan** uygulamasını açın. İlk açılışta **önemli uyarıları** okuyup onaylayın (dilerseniz dili hemen bu ekranda değiştirebilirsiniz).
2. Sağ üstteki durum göstergesini kontrol edin: **● Sistem servisine bağlı** yazmalı ve canlı sıcaklık değerleri (**Lazer Maks.**, **DMD Çipi**, **Fan 1 / 2**) görünmelidir.
3. **Sessiz Fan Kontrolünü ETKİNLEŞTİR (20% / 25%)** düğmesine basın:
   - Her iki fan da (sıcaklık düşükse) hemen sessiz `20% / 25%` seviyesine iner.
   - Artık **Ana Ekran (Home)** tuşuna basıp Netflix, YouTube veya HDMI izlemeye devam edebilirsiniz - sıcaklık izleme arka planda çalışmaya devam eder.
4. **Diğer ayarlar ve özellikler:**
   - **Açılışta başlat:** Projektör yeniden başlatıldığında sessiz kontrolü otomatik olarak geri açar (yalnızca kapatmadan önce aktifse).
   - **Dil:** Varsayılan olarak sistem dilini kullanır (`Türkçe`, `English`, `Deutsch`, `Français`, `Español`, `中文`; desteklenmiyorsa `English`) ve uygulama içinden anında değiştirilebilir.
   - **Güncellemeleri kontrol et (Doğrudan Uygulama İçi Güncelleyici):** Açılışta otomatik (veya düğme ile manuel) olarak GitHub sürümlerini (`Mekrip/Iris-QuietFan`) kontrol eder. Yeni bir sürüm varsa mavi bir bildirim çıkar; tıklayarak yeni APK'yı doğrudan projektöre indirip kurabilirsiniz (Android ilk seferde *"Bilinmeyen uygulamaları yükle"* izni ister).
   - **Tekli Fan Testi:** Fan seslerini/rulmanlarını kontrol etmek için **Fan 1**, **Fan 2** veya **İkisini** 5 saniye boyunca `%75` hızda çalıştırır (diğer fan güvenle dönmeye devam eder) ve ardından otomatik olarak önceki moda döner.
5. **%100 orijinal kontrole dönüş:**
   - İstediğiniz zaman **KAPAT ve kontrolü tamamen orijinal otomatiğe devret** düğmesine basın - arka plan servisi durur ve JMGO'nun orijinal kontrolü anında devralır.
   - Uygulamayı kaldırdığınızda projektörde hiçbir değişiklik kalmaz.

---

## Termal güvenlik eğrisi

Arka plan servisi her **3 saniyede bir** dahili lazer NTC sensörlerini (`L1-L3`, varsa `L4`) ve DMD sensörünü okur:

| Sıcaklık Koşulu | Hedef Fan 1 / Fan 2 | Aktif Kontrol |
|---|---|---|
| Lazer `< 45,0 °C` **ve** DMD `< 55,0 °C` | `20% / 25%` *(Sessiz)* | Iris QuietFan |
| Lazer `45,0 - 48,9 °C` **veya** DMD `55,0 - 59,9 °C` | `30% / 35%` *(Standart)* | Iris QuietFan |
| **Lazer `≥ 49,0 °C` veya DMD `≥ 60,0 °C`** | **Orijinal Auto/PID (`30% → 95%`)** | **JMGO Orijinal** |
| **Sensör hatası / Bekleme / Kapatma / Uygulama KAPALI** | **Orijinal Auto/PID** | **JMGO Orijinal** |

- **Rezonans Önleme:** `24% - 29%` ara aralığı, Iris Ultra'da hafif kasa/görüntü titreşimine yol açabildiği için bilinçli olarak atlanır.
- **Histerezis (`1,5 °C` / `2,5 °C`):** Sık devir değişimini önlemek için `30% / 35%` seviyesinden `≤ 43,5 °C` lazer (`≤ 53,0 °C` DMD) altında `20% / 25%` seviyesine, Orijinal Auto modundan ise `≤ 46,5 °C` lazer (`≤ 56,0 °C` DMD) altında geri döner.
- **Fabrika Koruması Her Zaman Aktif:** Orijinal Auto/PID'e devir, JMGO'nun yüksek sıcaklık rampasından (`52,5 °C → 45%`, `53,5 °C → 55%`, `54,5 °C → 70%`, `55,5 °C → 95%`) çok önce gerçekleşir ve donanımsal acil kapatma (`57,0 °C` lazer / `71,0 °C` DMD) her zaman devrededir.

---

## Teknik detaylar (deneyimli kullanıcılar ve geliştiriciler için)

### Sorunun kaynağı nasıl tespit edildi
1. **Canlı Telemetri ve Sysfs İncelemesi:**
   - Rootlanmamış orijinal bir Iris Ultra üzerinde (`MT9689`, Android 14 / Google TV, `V1.1.51.4`) standart salt okunur ADB incelemesiyle, üç lazer NTC sensörü `36,3-38,1 °C` ve DMD `38-39 °C` seviyesindeyken bile `/sys/class/jmgo_fan/duty` değerinin sürekli `30 35` olduğu görüldü.
2. **Firmware PID Yapılandırma Analizi:**
   - Projektörün middleware servisi (`jmgomiddle-01`, `com.jmgo.hippo` içinde) aktif çalışma yapılandırmasını `dumpsys jmgomiddle-01 --config` ile raporlar.
   - `V1.1.51.4` sürümünde Iris Ultra (`hw_version = 8`) için `FAN_PID_CONTROL_CONFIG` değeri `{48, 30, 35, 45}` (`[hedefSıcaklık, minFan, maxFan, geçişSıcaklığı]`) olarak ayarlanmış ve PID tabanı `30` (`FAN_CURVE` tablosunda `30% / 35%`) seviyesine çıkarılmıştır.
   - Buna karşın `FAN_CURVE` tablosu sessiz `{20, 20, 25}` kademesini hâlâ içerir ve aynı `shillong` platformundaki kardeş yapılandırmalar `{46, 20, 35, 44.0}` (minimum `20` → `20% / 25%`) kullanır.
   - Benzer şekilde Iris Ultra Max (`hw_version = 7`, 4 lazer sensörü) yapılandırması da minimum `30` tabanını (`{50, 30, 35, 47.0}`) kullandığından uygulama 4 lazer kanalını doğrudan destekler.

### Iris QuietFan arka planda nasıl çalışır
- **Root Yok / Sistem Değişikliği Yok:** `/system_ext` bölümü `dm-verity` (`enforcing`) ve kilitli bootloader (`oem.lock = 1`) ile korunmaktadır; uygulama sistem bölümlerine dokunmaz.
- **Standart Android Binder IPC:** Projektör middleware'i dışa açık bir Android servisi sunar (`com.jmgo.hippo` / `action.jmgo.middleware.service`). `JmgoBridge.java` standart `Context.bindService()` ile bağlanır ve DLP yönetici Binder'ını alır (`IJmGOSystemService` işlem `5` → `IJmGODlpManagerService`):
  - `getString(261)` - canlı JSON sensör telemetrisini okur (`dmd_temperatures`, `laser1..4_temperatures`, `camera_temperatures`).
  - `getInt(112)` / `setInt(112, mode)` - fan kontrol modunu okur/ayarlar (`0` = JMGO orijinal Auto/PID, `2` = özel hız için PID duraklatma).
  - `getIntArray(167)` / `setIntArray(167, [fan1, fan2])` - iki fanın PWM yüzdelerini okur/yazar (uygulama içinde güvenli minimum `20% / 25%` ile sınırlandırılmıştır).
- **Güvenli Yaşam Döngüsü:** `FanControlService`, `specialUse` ön plan servisi olarak çalışır, `ACTION_SCREEN_OFF` ve `ACTION_SHUTDOWN` olaylarını dinler; bekleme, sensör hatası, yüksek sıcaklık veya `onDestroy()` anında koşulsuz olarak `setInt(112, 0)` çağırır.
- **Doğrudan Güncelleme ve Uzaktan Duyurular (`GitHubClient.java`):**
  - Açılışta (ve manuel yenilemede) `https://api.github.com/repos/Mekrip/Iris-QuietFan/releases/latest` adresini kontrol eder (yalnızca HTTPS, indirmeler GitHub alan adlarıyla sınırlıdır) ve indirilen APK'yı salt okunur minimal `ContentProvider` (`ApkFileProvider.java`) üzerinden Android paket yükleyiciye aktarır.
  - Ayrıca `main` dalındaki [`announcements.json`](../announcements.json) dosyasını okur: GitHub'da bu dosyayı düzenleyerek (`"active": true` ve yeni `"id"`) uygulama içinde çok dilli duyuru bandı (`"info"`, `"warning"` veya `"alert"`) yayınlanabilir; kullanıcılar her duyuruyu kalıcı olarak gizleyebilir.
  - Hiçbir telemetri, analiz veya kişisel veri gönderilmez - yalnızca GitHub'a salt okunur GET istekleri yapılır.

> **Not:** Gelecekteki resmi bir JMGO firmware güncellemesi sessiz `20% / 25%` seviyesini doğrudan geri getirebilir (bu uygulamayı gereksiz kılar) veya `action.jmgo.middleware.service` erişimini kısıtlayabilir (bu durumda uygulama yalnızca «Bağlı değil» uyarısı gösterir ve orijinal Auto/PID normal çalışmaya devam eder).

---

## Kaynak koddan derleme

Bu proje bilinçli olarak **Gradle veya üçüncü parti bağımlılık içermez** ve standart Android SDK araçlarıyla ~3 saniyede derlenir.

### Gereksinimler
- **JDK 11+** (`javac` ve `keytool` - Android Studio'nun dahili JBR'si otomatik algılanır)
- **Android SDK**:
  - `build-tools` (ör. `34.0.0` - `36.1.0`)
  - `platforms/android-34` (veya daha yeni)

### Windows (PowerShell)
```powershell
.\build.ps1
```
Çıktı: `.\build\IrisQuietFan-v<version>.apk`

### Linux / macOS
```bash
chmod +x build.sh
./build.sh
```
Çıktı: `./build/IrisQuietFan-v<version>.apk`

### İsteğe bağlı: Özel İmzalama Keystore'u
Varsayılan olarak derleme betikleri yerel ve anonim bir `debug.keystore` oluşturur (`.gitignore` içinde hariç tutulur). Kendi yayın anahtarınızla imzalamak için derlemeden önce şu ortam değişkenlerini tanımlayın:
- `KEYSTORE_PATH`
- `KEYSTORE_PASS`
- `KEY_ALIAS`
- `KEY_PASS`

---

## Lisans

[MIT Lisansı](../LICENSE) altında yayınlanmıştır.
