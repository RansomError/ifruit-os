# ROM integration notes

This repository contains the first ROM-level implementation for LineageOS 24.0 / Redmi Note 8 (`ginkgo`):

- `../Android.bp` builds the existing Kotlin shell and ROM-only connectivity receiver directly with Soong as a platform-signed privileged app.
- `../product.mk` installs the HOME shell and removes the standard Launcher3 HOME packages.
- `local_manifests/ifruit-os.xml` checks this repository out at `packages/apps/ifruit-os`.
- `patches/device-xiaomi-ginkgo-lineage_ginkgo.mk.patch` includes the iFruit product makefile in the ginkgo product.
- `patches/frameworks-base-PhoneWindowManager-volume-gestures.patch` adds global multi-press rules to the framework's existing `SingleKeyGestureDetector`.
- `scripts/apply-ginkgo-integration.sh` checks both upstream trees and both patches before applying either.

The exact sync/build steps are in [BUILDING.md](BUILDING.md).

## Implemented in source

### Global hardware-key recognition

The framework patch registers two `SingleKeyRule` implementations in `PhoneWindowManager`:

- Volume Down ×3 → launches the standard Android dialer with `Intent.ACTION_DIAL`, only while the display is on, the device is unlocked, and no call is active or ringing.
- Volume Up ×2 → sends an explicit broadcast to the ROM-only connectivity receiver.
- Single Volume Up/Down → retain Android's normal volume handling.
- Power → not modified.

The rules only act when the default display was on at the start of the sequence, and they stay inactive during ringing or an ongoing call. Because the existing detector observes rather than consumes the volume events, multi-press sequences also produce the ordinary volume changes. This is deliberate in this first implementation and should be checked against the desired feel on the actual device. The framework patch leaves existing key combinations such as Volume Down + Power to the existing policy path.

### Privileged Internet toggle

The Soong-only `rom/system/src/org/ifruit/os/ConnectivityToggleReceiver.kt` runs inside the platform-signed privileged HOME app:

- Volume Up ×2 requests the receiver through `org.ifruit.os.action.TOGGLE_INTERNET`.
- If Wi-Fi or mobile data is enabled, the receiver requests both off; if both are off, it requests both on.
- Wi-Fi uses `WifiManager.setWifiEnabled`.
- Mobile data uses `TelephonyManager.setDataEnabledForReason(DATA_ENABLED_REASON_USER, ...)`.
- The receiver requires `android.permission.MODIFY_PHONE_STATE` from its sender and is included only in the platform Soong build.

This code is source-verified against the selected LineageOS 24.0 API use in SystemUI, but it has not yet been compiled inside a full platform build or tested on a phone. Hardware, modem and carrier restrictions can still reject a request; failures are logged separately for Wi-Fi and mobile data.

## Still required before release

- Compile the Soong module and full LineageOS image using the new source patches.
- Test boot, HOME resolution, volume actions, screenshot chord, lock/wake, incoming and active calls, SIM registration, Wi-Fi and mobile data on a physical `ginkgo`.
- Verify that the exact model is `ginkgo`, not Redmi Note 8T `willow`.
- Keep a known-good recovery and backup path before flashing.

No full ROM has been built, booted or tested on physical hardware yet. The patches are not proof that the ROM compiles; the server build is the next required verification.
