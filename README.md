# iFruit OS

Source starter for a genuine custom Android ROM targeting Xiaomi Redmi Note 8 (**ginkgo**).

This repository contains an Android HOME/WebView shell, a ROM-only privileged connectivity receiver, and initial LineageOS product/framework integration. It is **not yet a complete custom ROM and is not a flashable ZIP**.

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
- Triple Volume Down and double Volume Up are registered in the LineageOS framework policy, not the foreground Activity.
- The framework observes the multi-press gestures without consuming volume events, so the sequence also makes the normal volume changes. This behaviour needs a real-device feel check.
- Power handling is not changed.

## ROM integration files

- `Android.bp` — Soong module for platform-signed privileged system_ext app and ROM-only receiver.
- `product.mk` — adds `iFruitShell` and removes the standard Launcher3 HOME packages.
- `rom/local_manifests/ifruit-os.xml` — checks this project out as `packages/apps/ifruit-os`.
- `rom/patches/device-xiaomi-ginkgo-lineage_ginkgo.mk.patch` — includes the iFruit product makefile in the ginkgo product.
- `rom/patches/frameworks-base-PhoneWindowManager-volume-gestures.patch` — installs global triple-down and double-up rules.
- `rom/scripts/apply-ginkgo-integration.sh` — checks and applies both source patches.
- `rom/system/src/org/ifruit/os/ConnectivityToggleReceiver.kt` — toggles Wi-Fi and mobile data together with platform APIs.
- `rom/BUILDING.md` — sync and server build instructions.

See [ROM build instructions](rom/BUILDING.md) before renting a build server.

## Android prototype and CI

- `app/` — Android WebView HOME-shell prototype.
- `app/src/main/assets/sites.json` — the six exact site endpoints.
- `tools/test-key-gesture.sh` — tests the standalone gesture recognizer helper.
- `.github/workflows/` — tests gesture helper behaviour, checks ROM metadata and builds the standalone APK.

The CI APK build does not compile the full LineageOS framework or a flashable ROM.

## Current limitations — important

- The Soong/product/framework integration has not yet been compiled as part of a full LineageOS build.
- The connectivity receiver and global framework rules have not yet been tested on physical Redmi Note 8 hardware; Wi-Fi/modem permissions and carrier behaviour must be confirmed on-device.
- The system framework multi-press rule does not suppress the normal volume changes for the double/triple sequence.
- The project has not been compiled into a flashable ROM, booted, or tested on a physical Redmi Note 8.
- Do not flash the prototype APK or any unverified ZIP.

## Target platform

The target is LineageOS 24.0 for Redmi Note 8 (**ginkgo**), not Redmi Note 8T (**willow**):

- Device page: https://wiki.lineageos.org/devices/ginkgo/variant1/
- Build guide: https://wiki.lineageos.org/devices/ginkgo/build/variant1/
- Official device tree: https://github.com/LineageOS/android_device_xiaomi_ginkgo
- Kernel source: https://github.com/LineageOS/android_kernel_xiaomi_sm6125

The LineageOS build guide recommends around 64 GB RAM and 400 GB storage for recent branches. The 1 TB SSD at home is adequate if at least 400 GB is free; the PC's 16 GB RAM is below the stated recommendation, so use a server with sufficient RAM for the full build.
