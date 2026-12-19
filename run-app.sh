#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
export ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-$ANDROID_HOME}"
if [ -d "/usr/lib/jvm/java-21-openjdk-amd64" ]; then
  export JAVA_HOME="/usr/lib/jvm/java-21-openjdk-amd64"
fi

"$SCRIPT_DIR/gradlew" -p "$SCRIPT_DIR" assembleDebug
"$ANDROID_HOME/platform-tools/adb" install -r "$SCRIPT_DIR/app/build/outputs/apk/debug/app-debug.apk"
"$ANDROID_HOME/platform-tools/adb" shell am start -n com.artesao.app/.MainActivity
