#!/usr/bin/env bash
# Builds the debug APK. On Termux it points Gradle at Termux's native aapt2 binary.
set -euo pipefail
cd "$(dirname "$0")/.."

if [ -n "${TERMUX_VERSION:-}" ] && [ -x "${PREFIX:-/data/data/com.termux/files/usr}/bin/aapt2" ]; then
  ./gradlew assembleDebug \
    -Pandroid.aapt2FromMavenOverride="${PREFIX:-/data/data/com.termux/files/usr}/bin/aapt2" \
    "$@"
else
  ./gradlew assembleDebug "$@"
fi

echo
echo "APK: app/build/outputs/apk/debug/app-debug.apk"
