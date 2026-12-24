#!/bin/bash
set -e
cd "$(dirname "$0")"
export JAVA_HOME=$HOME/workspace/tools/jdk-17.0.21.1+2
export PATH=$JAVA_HOME/bin:$HOME/workspace/android-sdk/build-tools/35.0.0:$PATH
AJAR=$HOME/workspace/android-sdk/platforms/android-35/android.jar
rm -rf build && mkdir -p build/classes build/dex
aapt2 compile --dir res -o build/res.zip
aapt2 link -o build/unsigned.apk -I $AJAR --manifest AndroidManifest.xml build/res.zip --java build/gen --min-sdk-version 24 --target-sdk-version 35
javac -encoding UTF-8 -source 17 -target 17 -cp $AJAR -d build/classes $(find src build/gen -name "*.java")
d8 --lib $AJAR --min-api 24 --output build/dex $(find build/classes -name "*.class")
(cd build/dex && zip -q ../unsigned.apk classes.dex)
zipalign -f 4 build/unsigned.apk build/aligned.apk
[ -f debug.keystore ] || keytool -genkeypair -keystore debug.keystore -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -storepass android -keypass android -dname "CN=FPL Differential,O=FPL Differential,C=DE"
apksigner sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android --out FPL-Differential-0.1.0-debug.apk build/aligned.apk
apksigner verify FPL-Differential-0.1.0-debug.apk
echo BUILD_OK
