<#
.SYNOPSIS
    Builds and signs IrisQuietFan.apk without Gradle (Windows PowerShell).
.DESCRIPTION
    Auto-detects JDK (11+) and Android SDK (build-tools + platform >= 34).
    Outputs the signed APK to .\build\IrisQuietFan.apk.
    Optionally override paths via environment variables:
      ANDROID_HOME / ANDROID_SDK_ROOT, JAVA_HOME, KEYSTORE_PATH, KEYSTORE_PASS, KEY_ALIAS, KEY_PASS
#>
$ErrorActionPreference = "Stop"

$Root = $PSScriptRoot
$Build = Join-Path $Root "build"
$Gen = Join-Path $Build "gen"
$Obj = Join-Path $Build "obj"
$Dex = Join-Path $Build "dex"
$ResFlat = Join-Path $Build "res_flat"

# 1. Locate Android SDK
$SdkCandidates = @(@(
    $env:ANDROID_HOME,
    $env:ANDROID_SDK_ROOT,
    (Join-Path $env:LOCALAPPDATA "Android\Sdk")
) | Where-Object { $_ -and (Test-Path $_) })

if ($SdkCandidates.Count -eq 0) {
    throw "Android SDK not found. Set ANDROID_HOME or install Android SDK command-line tools."
}
$Sdk = $SdkCandidates[0]

$BuildToolsDir = Get-ChildItem (Join-Path $Sdk "build-tools") -Directory -ErrorAction SilentlyContinue |
    Sort-Object Name -Descending | Select-Object -First 1
if (-not $BuildToolsDir) {
    throw "No Android build-tools found under $Sdk\build-tools"
}
$BuildTools = $BuildToolsDir.FullName

$PlatformDir = Get-ChildItem (Join-Path $Sdk "platforms") -Directory -Filter "android-*" -ErrorAction SilentlyContinue |
    Sort-Object { [int]($_.Name -replace '^android-', '') } -Descending | Select-Object -First 1
if (-not $PlatformDir) {
    throw "No Android platform SDK found under $Sdk\platforms (need android-34 or newer)"
}
$AndroidJar = Join-Path $PlatformDir.FullName "android.jar"

# 2. Locate JDK (javac + keytool)
$Javac = $null
if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME "bin\javac.exe"))) {
    $Javac = Join-Path $env:JAVA_HOME "bin\javac.exe"
}
if (-not $Javac) {
    $cmd = Get-Command javac -ErrorAction SilentlyContinue
    if ($cmd) { $Javac = $cmd.Source }
}
if (-not $Javac) {
    # Check Android Studio bundled JBR via registry or standard install locations
    $studioCandidates = @(
        "C:\Program Files\Android\Android Studio\jbr\bin\javac.exe"
    )
    $regEntry = Get-ItemProperty `
        "HKLM:\SOFTWARE\Microsoft\Windows\CurrentVersion\Uninstall\*",
        "HKCU:\SOFTWARE\Microsoft\Windows\CurrentVersion\Uninstall\*",
        "HKLM:\SOFTWARE\WOW6432Node\Microsoft\Windows\CurrentVersion\Uninstall\*" `
        -ErrorAction SilentlyContinue |
        Where-Object { $_.DisplayName -match 'Android Studio' } | Select-Object -First 1
    if ($regEntry -and $regEntry.DisplayIcon) {
        $studioDir = Split-Path (Split-Path $regEntry.DisplayIcon -Parent) -Parent
        $studioCandidates = @((Join-Path $studioDir "jbr\bin\javac.exe")) + $studioCandidates
    }
    foreach ($c in $studioCandidates) {
        if (Test-Path $c) { $Javac = $c; break }
    }
}
if (-not $Javac) {
    throw "JDK (javac.exe) not found. Install JDK 11+ or Android Studio and set JAVA_HOME."
}
$JdkBin = Split-Path $Javac -Parent
$Keytool = Join-Path $JdkBin "keytool.exe"
$env:JAVA_HOME = Split-Path $JdkBin -Parent
$env:PATH = "$JdkBin;$env:PATH"

$Aapt2 = Join-Path $BuildTools "aapt2.exe"
$D8 = Join-Path $BuildTools "d8.bat"
$Zipalign = Join-Path $BuildTools "zipalign.exe"
$Apksigner = Join-Path $BuildTools "apksigner.bat"

Write-Host "Using SDK: $Sdk ($($BuildToolsDir.Name), $($PlatformDir.Name))"
Write-Host "Using JDK: $env:JAVA_HOME"

foreach ($tmpPath in @($Gen, $Obj, $Dex, $ResFlat, (Join-Path $Build "unsigned.apk"), (Join-Path $Build "aligned.apk"))) {
    if (Test-Path $tmpPath) { Remove-Item -Recurse -Force $tmpPath }
}
New-Item -ItemType Directory -Force -Path $Build, $Gen, $Obj, $Dex, $ResFlat | Out-Null

Write-Host "[1/5] Compiling resources..."
& $Aapt2 compile --dir (Join-Path $Root "res") -o (Join-Path $ResFlat "res.zip")
if ($LASTEXITCODE -ne 0) { throw "aapt2 compile failed" }

$UnsignedApk = Join-Path $Build "unsigned.apk"
& $Aapt2 link `
    -I $AndroidJar `
    --manifest (Join-Path $Root "AndroidManifest.xml") `
    --java $Gen `
    -o $UnsignedApk `
    (Join-Path $ResFlat "res.zip")
if ($LASTEXITCODE -ne 0) { throw "aapt2 link failed" }

Write-Host "[2/5] Compiling Java sources..."
$JavaFiles = @(Get-ChildItem -Path (Join-Path $Root "src"), $Gen -Filter "*.java" -Recurse | ForEach-Object { $_.FullName })
& $Javac --release 11 -encoding UTF-8 -cp $AndroidJar -d $Obj @JavaFiles
if ($LASTEXITCODE -ne 0) { throw "javac failed" }

Write-Host "[3/5] Dexing with d8..."
$ClassFiles = @(Get-ChildItem -Path $Obj -Filter "*.class" -Recurse | ForEach-Object { $_.FullName })
& $D8 --min-api 28 --lib $AndroidJar --output $Dex @ClassFiles
if ($LASTEXITCODE -ne 0) { throw "d8 failed" }

Write-Host "[4/5] Packaging & aligning APK..."
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
$Zip = [System.IO.Compression.ZipFile]::Open($UnsignedApk, [System.IO.Compression.ZipArchiveMode]::Update)
[System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($Zip, (Join-Path $Dex "classes.dex"), "classes.dex", [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
$Zip.Dispose()

$AlignedApk = Join-Path $Build "aligned.apk"
& $Zipalign -f -p 4 $UnsignedApk $AlignedApk
if ($LASTEXITCODE -ne 0) { throw "zipalign failed" }

Write-Host "[5/5] Signing APK..."
$Keystore = if ($env:KEYSTORE_PATH) { $env:KEYSTORE_PATH } else { Join-Path $Root "debug.keystore" }
$StorePass = if ($env:KEYSTORE_PASS) { $env:KEYSTORE_PASS } else { "android" }
$KeyAlias = if ($env:KEY_ALIAS) { $env:KEY_ALIAS } else { "irisquietfan" }
$KeyPass = if ($env:KEY_PASS) { $env:KEY_PASS } else { $StorePass }

if (-not (Test-Path $Keystore)) {
    Write-Host "Generating local debug keystore ($Keystore)..."
    & $Keytool -genkeypair -keystore $Keystore -storepass $StorePass -keypass $KeyPass `
        -alias $KeyAlias -keyalg RSA -keysize 2048 -validity 10000 `
        -dname "CN=IrisQuietFan, O=Mekrip" | Out-Null
    if ($LASTEXITCODE -ne 0) { throw "keytool failed" }
}

$ManifestContent = Get-Content (Join-Path $Root "AndroidManifest.xml") -Raw
$VerMatch = [regex]::Match($ManifestContent, 'android:versionName="([^"]+)"')
$VersionName = if ($VerMatch.Success) { $VerMatch.Groups[1].Value } else { "1.0.0" }

$OutApk = Join-Path $Build "IrisQuietFan-v$VersionName.apk"
& $Apksigner sign --ks $Keystore --ks-key-alias $KeyAlias --ks-pass "pass:$StorePass" --key-pass "pass:$KeyPass" --out $OutApk $AlignedApk
if ($LASTEXITCODE -ne 0) { throw "apksigner failed" }

Write-Host "SUCCESS: $OutApk"
Get-Item $OutApk | Select-Object FullName, Length
