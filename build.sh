#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
BT=${BT:-$ANDROID_HOME/build-tools/35.0.0}
JAR=${JAR:-$ANDROID_HOME/platforms/android-35/android.jar}
src=app/src/main
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
mkdir "$out/classes" "$out/dex"
"$BT/aapt2" compile --dir "$src/res" -o "$out/res.zip"
"$BT/aapt2" link -I "$JAR" --manifest "$src/AndroidManifest.xml" -A "$src/assets" -o "$out/base.apk" "$out/res.zip"
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -source 8 -target 8 -bootclasspath "$JAR:$BT/core-lambda-stubs.jar" -d "$out/classes" "$src"/java/nz/forge/coach/*.java
"$BT/d8" --min-api 26 --lib "$JAR" --output "$out/dex" "$out"/classes/nz/forge/coach/*.class
zip -qj "$out/base.apk" "$out/dex/classes.dex"
"$BT/zipalign" -f 4 "$out/base.apk" "$out/aligned.apk"
if [[ -z "${KEYSTORE:-}" ]]; then
 export STOREPASS=$(openssl rand -hex 20)
 KEYSTORE="$out/test.jks"
 keytool -genkeypair -keystore "$KEYSTORE" -storepass:env STOREPASS -alias forge -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Forge Test"
fi
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass env:STOREPASS --ks-key-alias forge --out Forge.apk "$out/aligned.apk"
"$BT/apksigner" verify --verbose Forge.apk
