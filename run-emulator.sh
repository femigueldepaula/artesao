#!/usr/bin/env bash
set -euo pipefail

export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
export ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-$ANDROID_HOME}"

exec "$ANDROID_HOME/emulator/emulator" \
  -avd Artesao_Pixel \
  -gpu auto \
  -no-boot-anim \
  -no-metrics \
  -netdelay none \
  -netspeed full \
  "$@"
