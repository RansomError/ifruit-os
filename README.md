# iFruit OS

Source starter for a genuine custom Android ROM targeting Xiaomi Redmi Note 8 (ginkgo).

This repository currently contains the first Android shell prototype. It is not yet a complete custom ROM and is not a flashable ZIP.

## The six requested web experiences

These exact pages were found on the public GTA Database navigation and checked live on 11 December 2026:

- iFruit: https://ifruit-sim.yifubei.top/
- GTA 6 Phone: https://www.antwen.cn/gta6/phone
- Lifeinvader: https://www.antwen.cn/lifeinvader
- Snapmatic: https://www.antwen.cn/snapmatic
- WhatUP: https://www.antwen.cn/whatup
- Eyefind: https://www.antwen.cn/phone

The WhatUP endpoint currently returns a sign-in page. The GTA 6 Phone page also contains links/apps for WhatUp and Snapmatic. The iFruit page links to the GTA 6 Phone experience. URLs are kept as original remote pages; the prototype does not download or rewrite their HTML, CSS, JavaScript or artwork.

## Requirements locked into the prototype

- The visible experience is restricted to the six requested websites; the shell does not add widgets, settings panels or unrelated apps.
- Website appearance and animations are left to their original pages.
- Volume Down ×3 opens the standard Android dialer.
- Volume Up ×2 sends a request to the ROM's privileged connectivity component to toggle internet connectivity.
- A single volume press is delayed briefly so a multi-press can be recognized; if it is not part of a shortcut, normal Android volume adjustment is performed.
- Power is not intercepted and keeps its normal Android behavior.

## Repository structure

- app/ — Android WebView HOME-shell prototype.
- app/src/main/assets/sites.json — the six exact site endpoints.
- rom/ — ROM integration notes and the privileged broadcast contract.
- tools/test-key-gesture.sh — dependency-free tests for the multi-press recognizer.
- .github/workflows/ — build and test workflow.

## Build the prototype on your PC

1. Install Android Studio and JDK 17.
2. Open this repository as an Android Studio project.
3. Let Gradle sync and build the app module.
4. The prototype loads iFruit first; navigation within the pages leads to the other GTA experiences.

The GitHub Actions workflow runs the gesture-recognizer tests and builds the Android app.

## Current limitations — important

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

The build guide recommends around 64 GB RAM and 400 GB storage for recent LineageOS branches. The 1 TB SSD at home is above the recommended storage capacity if at least 400 GB is free. The PC's 16 GB RAM is below the guide's stated 64 GB recommendation, so RAM is the limiting resource for a full ROM compile; the server or a RAM upgrade decision should be based on that.
