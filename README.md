# iFruit OS

Source starter for a genuine custom Android ROM targeting Xiaomi Redmi Note 8 (ginkgo).

This repository currently contains the first Android shell prototype. It is not yet a complete custom ROM and is not a flashable ZIP.

## Requirements locked into the prototype

- The visible experience is restricted to the six requested websites: iFruit, GTA 6 Phone, Lifeinvader, Snapmatic, WhatUP and Eyefind.
- Website HTML/CSS/JavaScript, appearance and animations are left to their original pages; the shell does not restyle them.
- Volume Down ×3 opens the standard Android dialer.
- Volume Up ×2 sends a request to the ROM's privileged connectivity component to toggle internet connectivity.
- A single volume press is delayed briefly so a multi-press can be recognized; if it is not part of a shortcut, normal Android volume adjustment is performed.
- Power is not intercepted and keeps its normal Android behavior.

## Repository structure

- app/ — Android WebView HOME-shell prototype.
- app/src/main/assets/sites.json — the six site entries. Exact URLs are left blank rather than guessed.
- rom/ — ROM integration notes and the privileged broadcast contract.
- tools/test-key-gesture.sh — dependency-free tests for the multi-press recognizer.
- .github/workflows/ — build and test workflow.

## Build the prototype on your PC

1. Install Android Studio and JDK 17.
2. Open this repository as an Android Studio project.
3. Let Gradle sync and build the app module.
4. Add the exact canonical URLs to app/src/main/assets/sites.json only after verifying them with their site owners.

The GitHub Actions workflow also builds the app and runs the gesture-recognizer tests.

## Current limitations — important

- The exact six site URLs are not in the repository yet. The code intentionally does not invent them.
- The Wi-Fi/mobile-data switch is a ROM service contract, not an implemented Android app-level toggle. The privileged receiver must be added to the custom ROM and tested on the actual device.
- Triple/double key handling currently lives in the foreground prototype Activity. A production ROM must move handling to a system-level component if it must work from the lock screen or while another activity is in front.
- The app has not yet been integrated into the LineageOS product build, compiled as a flashable ROM, or tested on a physical Redmi Note 8.
- Do not flash this prototype. It is source code for the development stage.

## Target platform

The official LineageOS wiki currently lists LineageOS 24.0 / Android 17 for Redmi Note 8 (ginkgo):

- Device page: https://wiki.lineageos.org/devices/ginkgo/variant1/
- Build guide: https://wiki.lineageos.org/devices/ginkgo/build/variant1/
- Official device tree: https://github.com/LineageOS/android_device_xiaomi_ginkgo
- Kernel source: https://github.com/LineageOS/android_kernel_xiaomi_sm6125

The build guide recommends around 64 GB RAM and 400 GB storage for recent LineageOS branches. Your 1 TB SSD is enough for the recommended storage capacity, but the PC's 16 GB RAM is below the guide's stated 64 GB recommendation. A server with sufficient RAM may still be useful for the full ROM compile; it is not required for this lightweight shell prototype.
