#!/usr/bin/env bash
set -euo pipefail

TOP="${ANDROID_BUILD_TOP:-$PWD}"
ROOT="$TOP/packages/apps/ifruit-os"

DEVICE_TREE="$TOP/device/xiaomi/ginkgo"
DEVICE_TARGET="$DEVICE_TREE/lineage_ginkgo.mk"
DEVICE_PATCH="$ROOT/rom/patches/device-xiaomi-ginkgo-lineage_ginkgo.mk.patch"

FRAMEWORK_TREE="$TOP/frameworks/base"
FRAMEWORK_TARGET="$FRAMEWORK_TREE/services/core/java/com/android/server/policy/PhoneWindowManager.java"
FRAMEWORK_PATCH="$ROOT/rom/patches/frameworks-base-PhoneWindowManager-volume-gestures.patch"

if [[ ! -f "$TOP/build/envsetup.sh" ]]; then
    echo "Run this script from the Android source root (where build/envsetup.sh exists)." >&2
    exit 2
fi
if [[ ! -f "$DEVICE_TARGET" || ! -f "$FRAMEWORK_TARGET" ||
      ! -f "$DEVICE_PATCH" || ! -f "$FRAMEWORK_PATCH" ]]; then
    echo "Missing ginkgo/framework source or iFruit patches. Run repo sync first." >&2
    exit 2
fi

APPLY_DEVICE=1
if grep -q 'packages/apps/ifruit-os/product.mk' "$DEVICE_TARGET"; then
    APPLY_DEVICE=0
fi

APPLY_FRAMEWORK=1
if grep -q 'IfruitVolumeDownRule' "$FRAMEWORK_TARGET" &&
        grep -q 'IfruitVolumeUpRule' "$FRAMEWORK_TARGET"; then
    APPLY_FRAMEWORK=0
fi

# Check every required patch before changing either upstream checkout.
if [[ "$APPLY_DEVICE" -eq 1 ]]; then
    git -C "$DEVICE_TREE" apply --check "$DEVICE_PATCH"
fi
if [[ "$APPLY_FRAMEWORK" -eq 1 ]]; then
    git -C "$FRAMEWORK_TREE" apply --check "$FRAMEWORK_PATCH"
fi

if [[ "$APPLY_DEVICE" -eq 1 ]]; then
    git -C "$DEVICE_TREE" apply "$DEVICE_PATCH"
    echo "Applied iFruit product integration to device/xiaomi/ginkgo/lineage_ginkgo.mk."
else
    echo "Ginkgo product integration is already applied."
fi

if [[ "$APPLY_FRAMEWORK" -eq 1 ]]; then
    git -C "$FRAMEWORK_TREE" apply "$FRAMEWORK_PATCH"
    echo "Applied iFruit global volume-key rules to frameworks/base."
else
    echo "iFruit framework key rules are already applied."
fi
