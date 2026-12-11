# ROM integration notes

This folder documents the boundary between the app prototype and the LineageOS platform. It does not contain a complete LineageOS device tree or flashable image.

## HOME component

After the Android app has been built and reviewed, add it to the ginkgo product configuration as a system app and configure the HOME role/preferred activity in the ROM product. Keep the system's required telephony, permission, update, security, Wi-Fi and mobile-data services installed; they remain background platform services and are not extra user-facing app screens.

## Hardware-key behavior

The prototype recognizes shortcuts while its Activity is foregrounded. Production behavior must be moved to a system-level key-event handler so it can work consistently while the screen is unlocked and the WebView shell is active. Preserve the regular Power key behavior.

- Volume Down ×3 → Intent.ACTION_DIAL.
- Volume Up ×2 → send the signature-protected request described below.
- Single Volume Up/Down → normal suggested-stream volume adjustment after the gesture window.

## Connectivity service contract

The prototype sends an explicit, signature-protected broadcast:

- Action: org.ifruit.os.action.TOGGLE_INTERNET
- Target package: org.ifruit.os.system
- Required permission: org.ifruit.os.permission.CONTROL_CONNECTIVITY

The receiving privileged service is NOT implemented yet. It must be added to the ROM with a signature-level permission and use the exact APIs/framework hooks available in the chosen LineageOS branch to change Wi-Fi and mobile-data state. Do not attempt to bypass Android's permission model from the ordinary WebView process.

## Before any device flash

- Confirm the exact model and codename (ginkgo, not willow/Redmi Note 8T).
- Build and boot the base LineageOS image first.
- Integrate the HOME component and privileged service as separate, reviewable changes.
- Test calling, emergency-call availability, SIM registration, Wi-Fi, mobile data, sound, screen lock/wake and recovery.
