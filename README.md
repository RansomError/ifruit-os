# iFruit OS

Source starter for a genuine custom Android ROM targeting Xiaomi Redmi Note 8 (**ginkgo**).

This repository contains an Android HOME/WebView shell prototype plus the first LineageOS product-integration files. It is **not yet a complete custom ROM and is not a flashable ZIP**.

## The six requested web experiences

These exact pages were found on the public GTA Database navigation and checked live on 11 December 2026:

- iFruit: https://ifruit-sim.yifubei.top/
- GTA 6 Phone: https://www.antwen.cn/gta6/phone
- Lifeinvader: https://www.antwen.cn/lifeinvader
- Snapmatic: https://www.antwen.cn/snapmatic
- WhatUP: https://www.antwen.cn/whatup
- Eyefind: https://www.antwen.cn/phone

The WhatUP endpoint currently returns a sign-in page. The GTA 6 Phone page also contains links/apps for WhatUp and Snapmatic. The iFruit page links to the GTA 6 Phone experience. URLs are kept as original remote pages; the prototype does not download or rewrite their HTML, CSS, JavaScript or artwork.

## User-facing requirements

- The HOME shell opens the iFruit experience first and keeps the original site UI.
- Only the six requested web experiences are configured; no custom widgets, settings panels or unrelated home-screen apps are added.
- Volume Down ×3 opens the standard Android dialer (currently only while the prototype Activity is foregrounded).
- Volume Up ×2 sends a protected request to the future ROM connectivity component.
- Power retains normal Android behavior.

## ROM integration files now included

- `Android.bp` — native Soong build definition for a platform-signed privileged system_ext app.
- `product.mk` — adds `iFruitShell` and removes the stock Launcher3 HOME packages.
- `rom/local_manifests/ifruit-os.xml` — checks this project out as `packages/apps/ifruit-os`.
- `rom/patches/device-xiaomi-ginkgo-lineage_ginkgo.mk.patch` — includes the iFruit product makefile in the ginkgo product.
- `rom/scripts/apply-ginkgo-integration.sh` — applies that patch only after checking the Android source tree and patch context.
- `rom/BUILDING.md` — server/source sync and build instructions.

See [ROM build instructions](rom/BUILDING.md) before renting a build server.

## Android prototype

- `app/` — Android WebView HOME-shell prototype.
- `app/src/main/assets/sites.json` — the six exact site endpoints.
- `tools/test-key-gesture.sh` — dependency-free tests for the multi-press recognizer.
- `.github/workflows/` — Android app CI and static ROM-integration checks.

The GitHub Actions workflow tests the gesture recognizer, checks the ROM integration metadata, and builds the prototype APK. That is not equivalent to compiling the full LineageOS image.

## Current limitations — important

- The privileged broadcast receiver that actually toggles Wi-Fi and mobile data is **not implemented yet**.
- The Volume Down ×3 and Volume Up ×2 logic still lives in the foreground Activity; the framework-level handler needed for lock-screen/global operation is **not implemented yet**.
- The Soong/product integration files have not yet been tested by a full LineageOS build.
- The project has not been compiled into a flashable ROM, booted, or tested on a physical Redmi Note 8.
- Do not flash the prototype APK. Wait for a complete ROM build and device validation.

## Target platform

The target is LineageOS 24.0 for Redmi Note 8 (**ginkgo**), not Redmi Note 8T (**willow**):

- Device page: https://wiki.lineageos.org/devices/ginkgo/variant1/
- Build guide: https://wiki.lineageos.org/devices/ginkgo/build/variant1/
- Official device tree: https://github.com/LineageOS/android_device_xiaomi_ginkgo
- Kernel source: https://github.com/LineageOS/android_kernel_xiaomi_sm6125

The LineageOS build guide recommends around 64 GB RAM and 400 GB storage for recent branches. The 1 TB SSD at home is adequate if at least 400 GB is free; the PC's 16 GB RAM is below the stated recommendation, so use a server with sufficient RAM for the full build.
