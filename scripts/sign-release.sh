#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${ANDROID_HOME:?Set ANDROID_HOME to your Android SDK directory}"
version=$(sed -n "s/^ *versionName '\(.*\)'/\1/p" app/build.gradle)
apk="dist/ThorDockAudio-$version.apk"
signer="$ANDROID_HOME/build-tools/34.0.0/apksigner"
key=${THOR_KEYSTORE:-signing.p12}
pass=${THOR_PASSWORD_FILE:-signing.pass}
[[ -f "$key" && -f "$pass" ]] || { echo "Missing local signing files" >&2; exit 1; }
./gradlew testDebugUnitTest lintDebug assembleRelease
mkdir -p dist
"$signer" sign --v4-signing-enabled false --ks "$key" --ks-pass "file:$pass" \
    --out "$apk" app/build/outputs/apk/release/app-release-unsigned.apk
"$signer" verify --print-certs "$apk"
(cd dist && sha256sum "${apk##*/}" > SHA256SUMS && sha256sum -c SHA256SUMS)
