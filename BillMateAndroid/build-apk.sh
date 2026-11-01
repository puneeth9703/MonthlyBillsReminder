#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if [[ -x ./gradlew ]]; then
  ./gradlew --no-daemon assembleDebug
elif command -v gradle >/dev/null 2>&1; then
  gradle --no-daemon assembleDebug
else
  echo 'Gradle not found. Install Gradle or add a Gradle wrapper (gradle wrapper --gradle-version 8.9).' >&2
  exit 1
fi
echo "APK: $(pwd)/app/build/outputs/apk/debug/app-debug.apk"
