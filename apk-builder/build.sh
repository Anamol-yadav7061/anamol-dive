#!/usr/bin/env bash
# Build Anamol Dive APK (WebView shell + bundled web prototype).
# Runs compilation inside the Android SDK container via `adev`, then signs on host.
set -euo pipefail
PROJ="$(cd "$(dirname "$0")" && pwd)"
REMOTE="/data/user/0/ai.antigem/files/home/projects/anamol-dive/apk-builder"

echo "==> clean"
rm -rf "$PROJ/build" "$PROJ/gen"
mkdir -p "$PROJ/build/classes" "$PROJ/build/dex" "$PROJ/gen"

echo "==> compile + dex inside SDK container"
adev "cd $REMOTE && \
  export SDK=/root/android-sdk && \
  BT=\$SDK/build-tools/36.0.0 && \
  PLATFORM=\$SDK/platforms/android-35/android.jar && \
  \$BT/aapt2 compile --dir app/src/main/res -o build/res.zip && \
  \$BT/aapt2 link -o build/base.apk -I \$PLATFORM \
    --manifest AndroidManifest.xml -R build/res.zip --java gen \
    --min-sdk-version 26 --target-sdk-version 35 \
    --version-code 1 --version-name 1.0.0 --auto-add-overlay && \
  javac --release 11 -classpath \$PLATFORM -d build/classes \
    gen/com/anamoldive/app/R.java app/src/main/java/com/anamoldive/app/*.java && \
  \$BT/d8 --release --min-api 26 --lib \$PLATFORM --output build/dex \
    \$(find build/classes -name '*.class')"

echo "==> package dex + assets into APK"
cp "$PROJ/build/base.apk" "$PROJ/build/unsigned.apk"
( cd "$PROJ/build/dex" && zip -q -j ../unsigned.apk classes.dex )
( cd "$PROJ/app/src/main/assets" && zip -r -q "$PROJ/build/unsigned.apk" www )

echo "==> zipalign"
zipalign -f -p 4 "$PROJ/build/unsigned.apk" "$PROJ/build/aligned.apk"

echo "==> signing key"
if [ ! -f "$PROJ/keystore.jks" ]; then
  keytool -genkeypair -keystore "$PROJ/keystore.jks" -storepass anamol123 -keypass anamol123 \
    -alias anamol -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Anamol Dive, O=Anamol, C=IN" >/dev/null 2>&1
fi

echo "==> sign"
apksigner sign --ks "$PROJ/keystore.jks" --ks-pass pass:anamol123 --key-pass pass:anamol123 \
  --out "$PROJ/Anamol-Dive-v1.0.0.apk" "$PROJ/build/aligned.apk"

echo "==> verify"
apksigner verify "$PROJ/Anamol-Dive-v1.0.0.apk" && echo "SIGNATURE OK"
aapt2 dump badging "$PROJ/Anamol-Dive-v1.0.0.apk" 2>/dev/null | head -6 || true
ls -lh "$PROJ/Anamol-Dive-v1.0.0.apk"
echo "==> BUILD OK"
