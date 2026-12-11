#!/usr/bin/env bash
set -euo pipefail

TOP="${ANDROID_BUILD_TOP:-$PWD}"
PATCH="$TOP/packages/apps/ifruit-os/rom/patches/device-xiaomi-ginkgo-lineage_ginkgo.mk.patch"
DEVICE_TREE="$TOP/device/xiaomi/ginkgo"
TARGET="$DEVICE_TREE/lineage_ginkgo.mk"

if [[ ! -f "$TOP/build/envsetup.sh" ]]; then
    echo "Run this script from the Android source root (where build/envsetup.sh exists)." >&2
    exit 2
fi
if [[ ! -f "$PATCH" || ! -f "$TARGET" ]]; then
    echo "Missing iFruit patch or ginkgo device product file. Run repo sync first." >&2
    exit 2
fi

if grep -q 'packages/apps/ifruit-os/product.mk' "$TARGET"; then
    echo "iFruit product include is already present; no change made."
    exit 0
fi

git -C "$DEVICE_TREE" apply --check "$PATCH"
git -C "$DEVICE_TREE" apply "$PATCH"
echo "Applied iFruit OS product integration to device/xiaomi/ginkgo/lineage_ginkgo.mk."
