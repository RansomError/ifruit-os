# iFruit OS

A custom Android ROM project for Xiaomi Redmi Note 8 (ginkgo).

## Current development snapshot

The latest source prototype is in the **prototype/android-shell** branch:

- [Browse prototype source](https://github.com/RansomError/ifruit-os/tree/prototype/android-shell)
- [Download prototype source ZIP](https://github.com/RansomError/ifruit-os/archive/refs/heads/prototype/android-shell.zip)
- [Draft pull request #1](https://github.com/RansomError/ifruit-os/pull/1)

The prototype contains a fullscreen Android WebView shell, the six verified GTA-inspired site endpoints, the requested key-gesture recognizer, a ROM connectivity-service contract, and GitHub Actions build/test workflow.

## Important status

This is **not yet a complete custom ROM or a flashable image**. The privileged internet-toggle service and system-level key handling still need to be implemented in the LineageOS 24.0 platform tree, then tested on a physical Redmi Note 8. Do not flash the prototype APK as a ROM.

See the development branch README for build instructions and the exact implementation status.
