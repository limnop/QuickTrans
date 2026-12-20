#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
keys="${QUICKTRANS_SIGNING_DIR:-$HOME/.local/share/quicktrans-signing}"
sdk="${ANDROID_HOME:-$(sed -n 's/^sdk.dir=//p' local.properties)}"
tools="$sdk/build-tools/35.0.0"
./gradlew assembleRelease "$@"
out=build/outputs/apk/release
apk="$out/QuickTrans-release.apk"
"$tools/zipalign" -c 4 "$out/QuickTrans-release-unsigned.apk"
"$tools/apksigner" sign --ks "$keys/release.p12" --ks-key-alias quicktrans \
    --ks-pass "file:$keys/password" --out "$apk" "$out/QuickTrans-release-unsigned.apk"
"$tools/apksigner" verify --verbose "$apk"
du -h "$apk"
