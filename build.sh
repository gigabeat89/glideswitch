#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
LEGACY_TOOLCHAIN="$(pwd)/../toolchain"
if [[ -z "${JAVA_HOME:-}" && -d "$LEGACY_TOOLCHAIN/jdk-21.0.13+9/Contents/Home" ]]; then
  export JAVA_HOME="$LEGACY_TOOLCHAIN/jdk-21.0.13+9/Contents/Home"
fi
if [[ -n "${JAVA_HOME:-}" ]]; then export PATH="$JAVA_HOME/bin:$PATH"; fi
CAPS_SDK_ROOT="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/Library/Android/sdk}}"
TOOLS="${BUILD_TOOLS_DIR:-$CAPS_SDK_ROOT/build-tools/${BUILD_TOOLS_VERSION:-36.0.0}}"
if [[ ! -d "$TOOLS" && -z "${BUILD_TOOLS_DIR:-}" && -d "$LEGACY_TOOLCHAIN/build-tools/android-16" ]]; then
  TOOLS="$LEGACY_TOOLCHAIN/build-tools/android-16"
fi
ANDROID_JAR="${ANDROID_JAR:-$CAPS_SDK_ROOT/platforms/android-${ANDROID_PLATFORM:-32}/android.jar}"
if [[ ! -f "$ANDROID_JAR" && -f "$LEGACY_TOOLCHAIN/platform/android-12/android.jar" ]]; then
  ANDROID_JAR="$LEGACY_TOOLCHAIN/platform/android-12/android.jar"
fi
if [[ ! -f "$ANDROID_JAR" || ! -f "$TOOLS/aapt2" ]]; then
  echo 'Android SDK not found. Set ANDROID_SDK_ROOT, or ANDROID_JAR and BUILD_TOOLS_DIR. See BUILDING.md.' >&2
  exit 1
fi
python3 - <<'PY'
from pathlib import Path
import shutil
for name in ('classes','dex','generated'):
    target=Path('build')/name
    if target.exists():shutil.rmtree(target)
    target.mkdir(parents=True)
PY
chmod +x "$TOOLS/aapt2" "$TOOLS/zipalign" "$TOOLS/d8" "$TOOLS/apksigner"
python3 generate_layout.py
"$TOOLS/aapt2" compile --dir res -o build/resources.zip
"$TOOLS/aapt2" link -I "$ANDROID_JAR" --manifest AndroidManifest.xml --java build/generated -o build/unsigned.apk build/resources.zip
find src build/generated -name '*.java' > build/sources.txt
javac --release 8 -classpath "$ANDROID_JAR" -d build/classes @build/sources.txt
jar cf build/classes.jar -C build/classes .
"$TOOLS/d8" --min-api 26 --lib "$ANDROID_JAR" --output build/dex build/classes.jar
cp build/unsigned.apk build/with-dex.apk
(cd build/dex && zip -q ../with-dex.apk classes.dex)
"$TOOLS/zipalign" -f 4 build/with-dex.apk build/aligned.apk
if [[ ! -f build/local-signing.p12 ]]; then
  keytool -genkeypair -keystore build/local-signing.p12 -storepass android -keypass android -alias caps-lite -keyalg RSA -keysize 3072 -validity 3650 -dname 'CN=Caps Language Lite Local Build'
fi
"$TOOLS/apksigner" sign --ks build/local-signing.p12 --ks-pass pass:android --key-pass pass:android --out build/huawei-caps-lite.apk build/aligned.apk
"$TOOLS/apksigner" verify --verbose build/huawei-caps-lite.apk
