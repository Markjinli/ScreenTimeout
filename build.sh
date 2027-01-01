set -eu
sdk=${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}
mkdir -p classes tests dex
javac -d tests Duration.java Test.java
java -ea -cp tests cc.local.screentimeout.Test
aapt package -f -M AndroidManifest.xml -S res -I "$sdk" -F raw.apk
javac --release 8 -cp "$sdk" -d classes Main.java Duration.java
"${D8:-d8}" --min-api 23 --lib "$sdk" --output dex classes/cc/local/screentimeout/*.class
jar uf raw.apk -C dex classes.dex
zipalign -f 4 raw.apk aligned.apk
umask 077
if [ ! -f release.p12 ]; then
openssl rand -hex 24 > pass
keytool -genkeypair -keystore release.p12 -alias timeout -keyalg RSA -keysize 3072 -validity 10000 -dname CN=ScreenTimeout -storepass:file pass
fi
apk=ScreenTimeout-1.1.apk
apksigner sign --ks release.p12 --ks-pass file:pass --out "$apk" aligned.apk
apksigner verify --verbose "$apk"
zipalign -c 4 "$apk"
aapt dump badging "$apk" | grep -E 'package:|Version:|permission:|launchable-activity:'
