# ROM integration notes

This repository now contains the first build integration for LineageOS 24.0 / Redmi Note 8 (`ginkgo`):

- `../Android.bp` builds the existing Kotlin shell directly with Soong as a platform-signed privileged app.
- `../product.mk` includes the shell in the product and removes the standard Launcher3 HOME packages.
- `local_manifests/ifruit-os.xml` checks the repository out at `packages/apps/ifruit-os`.
- `patches/device-xiaomi-ginkgo-lineage_ginkgo.mk.patch` adds the product makefile to the ginkgo product.
- `scripts/apply-ginkgo-integration.sh` checks the device product file and applies the patch safely.

The exact build and sync steps are in [BUILDING.md](BUILDING.md).

## Still required before this is a genuine iFruit OS ROM

### System-wide volume-key behavior

The current recognizer runs only while the HOME Activity is foregrounded. Production behavior must be implemented in the Android input policy/framework so the gestures work outside the app without breaking regular volume changes, the screenshot chord, accessibility shortcuts, emergency calling, or Power behavior.

- Volume Down ×3 → launch the standard dialer.
- Volume Up ×2 → request an Internet toggle.
- Single Volume Up/Down → retain normal volume behavior after the gesture window.
- Power → untouched.

### Privileged connectivity component

The app currently sends an explicit, signature-protected broadcast contract:

- Action: `org.ifruit.os.action.TOGGLE_INTERNET`
- Target package: `org.ifruit.os.system`
- Required permission: `org.ifruit.os.permission.CONTROL_CONNECTIVITY`

The receiving privileged service is **not implemented yet**. It must use the exact APIs and permission model of the selected LineageOS branch to change Wi-Fi and mobile-data state. Do not attempt to bypass Android's permission model from the ordinary WebView process.

### Device and safety validation

Before any flash:

- Confirm exact model/codename (`ginkgo`, not `willow`).
- Build and boot the base LineageOS image first.
- Compile the Soong app module and the full ROM.
- Test normal calls, emergency-call availability, SIM registration, Wi-Fi, mobile data, sound, screen lock/wake, HOME resolution, recovery and OTA behavior.
- Keep a known-good recovery/backup path.

No full ROM has been built or tested on physical hardware yet.
