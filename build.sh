#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BUILD="$ROOT/build"
GEN="$BUILD/gen"
OBJ="$BUILD/obj"
DEX="$BUILD/dex"
RES_FLAT="$BUILD/res_flat"

# 1. Locate Android SDK
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [ -z "$SDK" ]; then
  for cand in "$HOME/Android/Sdk" "$HOME/Library/Android/sdk" "/usr/lib/android-sdk"; do
    if [ -d "$cand" ]; then SDK="$cand"; break; fi
  done
fi
if [ -z "$SDK" ] || [ ! -d "$SDK" ]; then
  echo "Error: Android SDK not found. Set ANDROID_HOME." >&2
  exit 1
fi

BUILD_TOOLS="$(ls -d "$SDK"/build-tools/* 2>/dev/null | sort -V | tail -n 1)"
PLATFORM_DIR="$(ls -d "$SDK"/platforms/android-* 2>/dev/null | sort -V | tail -n 1)"
ANDROID_JAR="$PLATFORM_DIR/android.jar"

if [ -z "$BUILD_TOOLS" ] || [ ! -f "$ANDROID_JAR" ]; then
  echo "Error: Missing build-tools or android.jar in $SDK" >&2
  exit 1
fi

command -v javac >/dev/null 2>&1 || { echo "Error: javac (JDK 11+) not found in PATH." >&2; exit 1; }

echo "Using SDK: $SDK ($(basename "$BUILD_TOOLS"), $(basename "$PLATFORM_DIR"))"

rm -rf "$BUILD"
mkdir -p "$GEN" "$OBJ" "$DEX" "$RES_FLAT"

echo "[1/5] Compiling resources..."
"$BUILD_TOOLS/aapt2" compile --dir "$ROOT/res" -o "$RES_FLAT/res.zip"
"$BUILD_TOOLS/aapt2" link \
  -I "$ANDROID_JAR" \
  --manifest "$ROOT/AndroidManifest.xml" \
  --java "$GEN" \
  -o "$BUILD/unsigned.apk" \
  "$RES_FLAT/res.zip"

echo "[2/5] Compiling Java sources..."
mapfile -t JAVA_FILES < <(find "$ROOT/src" "$GEN" -name "*.java")
javac --release 11 -encoding UTF-8 -cp "$ANDROID_JAR" -d "$OBJ" "${JAVA_FILES[@]}"

echo "[3/5] Dexing with d8..."
mapfile -t CLASS_FILES < <(find "$OBJ" -name "*.class")
"$BUILD_TOOLS/d8" --min-api 28 --lib "$ANDROID_JAR" --output "$DEX" "${CLASS_FILES[@]}"

echo "[4/5] Packaging & aligning APK..."
(cd "$DEX" && zip -q "$BUILD/unsigned.apk" classes.dex)
"$BUILD_TOOLS/zipalign" -f -p 4 "$BUILD/unsigned.apk" "$BUILD/aligned.apk"

echo "[5/5] Signing APK..."
KEYSTORE="${KEYSTORE_PATH:-$ROOT/debug.keystore}"
STOREPASS="${KEYSTORE_PASS:-android}"
KEYALIAS="${KEY_ALIAS:-irisquietfan}"
KEYPASS="${KEY_PASS:-$STOREPASS}"

if [ ! -f "$KEYSTORE" ]; then
  echo "Generating local debug keystore ($KEYSTORE)..."
  keytool -genkeypair -keystore "$KEYSTORE" -storepass "$STOREPASS" -keypass "$KEYPASS" \
    -alias "$KEYALIAS" -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=IrisQuietFan, O=Mekrip" >/dev/null 2>&1
fi

VERSION_NAME="$(sed -n 's/.*android:versionName="\([^"]*\)".*/\1/p' "$ROOT/AndroidManifest.xml" | head -n 1)"
VERSION_NAME="${VERSION_NAME:-1.0.0}"
OUT_APK="$BUILD/IrisQuietFan-v${VERSION_NAME}.apk"
"$BUILD_TOOLS/apksigner" sign \
  --ks "$KEYSTORE" --ks-key-alias "$KEYALIAS" \
  --ks-pass "pass:$STOREPASS" --key-pass "pass:$KEYPASS" \
  --out "$OUT_APK" "$BUILD/aligned.apk"

echo "SUCCESS: $OUT_APK"
ls -lh "$OUT_APK"
