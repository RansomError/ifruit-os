#!/usr/bin/env python3
"""Static checks for the iFruit OS ROM integration metadata."""

from pathlib import Path
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]


def require(condition: bool, message: str) -> None:
    if not condition:
        raise SystemExit(f"ROM integration validation failed: {message}")


bp = (ROOT / "Android.bp").read_text(encoding="utf-8")
require('name: "iFruitShell"' in bp, "Soong module name is missing")
require('manifest: "app/src/main/AndroidManifest.xml"' in bp, "Soong manifest path is missing")
require('"rom/system/src/**/*.kt"' in bp, "ROM-only Kotlin source is not compiled by Soong")
require('asset_dirs: ["app/src/main/assets"]' in bp, "site assets are not packaged")
require("platform_apis: true" in bp, "platform APIs are not enabled")
require('certificate: "platform"' in bp, "platform signing is not configured")
require("privileged: true" in bp and "system_ext_specific: true" in bp,
        "app is not configured as a privileged system_ext app")

manifest = ET.parse(ROOT / "app/src/main/AndroidManifest.xml").getroot()
require(manifest.attrib.get("package") == "org.ifruit.os",
        "Android manifest package must match the Kotlin namespace")
application = manifest.find("application")
require(application is not None, "application block is missing")
require(application.find("activity") is not None, "HOME activity is missing")
receiver = application.find("receiver")
require(receiver is not None, "connectivity receiver is missing")
require(receiver.attrib.get("{http://schemas.android.com/apk/res/android}name") == ".ConnectivityToggleReceiver",
        "wrong connectivity receiver class")
require(receiver.attrib.get("{http://schemas.android.com/apk/res/android}exported") == "true",
        "framework broadcast requires an exported receiver")
require(receiver.attrib.get("{http://schemas.android.com/apk/res/android}permission") == "android.permission.MODIFY_PHONE_STATE",
        "connectivity receiver is not protected by MODIFY_PHONE_STATE")

uses_permissions = {
    item.attrib.get("{http://schemas.android.com/apk/res/android}name")
    for item in manifest.findall("uses-permission")
}
for permission in (
    "android.permission.INTERNET",
    "android.permission.ACCESS_NETWORK_STATE",
    "android.permission.ACCESS_WIFI_STATE",
    "android.permission.CHANGE_WIFI_STATE",
    "android.permission.MODIFY_PHONE_STATE",
):
    require(permission in uses_permissions, f"missing manifest permission: {permission}")

receiver_source = ROOT / "rom/system/src/org/ifruit/os/ConnectivityToggleReceiver.kt"
require(receiver_source.is_file(), "privileged connectivity receiver source is missing")
receiver_text = receiver_source.read_text(encoding="utf-8")
require("WifiManager" in receiver_text and "setWifiEnabled" in receiver_text,
        "Wi-Fi toggle implementation is missing")
require("TelephonyManager" in receiver_text and "setDataEnabledForReason" in receiver_text,
        "mobile-data toggle implementation is missing")
require("org.ifruit.os.action.TOGGLE_INTERNET" in receiver_text,
        "connectivity broadcast action does not match")

local_manifest = ET.parse(ROOT / "rom/local_manifests/ifruit-os.xml").getroot()
projects = local_manifest.findall("project")
require(len(projects) == 1, "expected exactly one iFruit project in local manifest")
project = projects[0]
require(project.attrib.get("name") == "RansomError/ifruit-os", "wrong project name")
require(project.attrib.get("path") == "packages/apps/ifruit-os", "wrong checkout path")
require(project.attrib.get("revision") == "prototype/android-shell", "wrong branch")

product = (ROOT / "product.mk").read_text(encoding="utf-8")
require("iFruitShell" in product, "product does not install iFruitShell")
for launcher in ("Launcher3QuickStep", "Launcher3QuickStepGo", "Launcher3Overlay"):
    require(launcher in product, f"product does not exclude {launcher}")

device_patch = (ROOT / "rom/patches/device-xiaomi-ginkgo-lineage_ginkgo.mk.patch").read_text(
    encoding="utf-8"
)
require("device/xiaomi/ginkgo/device.mk" in device_patch, "ginkgo patch context is missing")
require("packages/apps/ifruit-os/product.mk" in device_patch, "ginkgo patch does not include product.mk")

framework_patch = (
    ROOT / "rom/patches/frameworks-base-PhoneWindowManager-volume-gestures.patch"
).read_text(encoding="utf-8")
require("IfruitVolumeDownRule" in framework_patch and "KEYCODE_VOLUME_DOWN" in framework_patch,
        "global triple-Volume-Down rule is missing")
require("Intent.ACTION_DIAL" in framework_patch, "triple-press dialer action is missing")
require("keyguardOn()" in framework_patch, "dialer shortcut must not launch over the lock screen")
require("IfruitVolumeUpRule" in framework_patch and "KEYCODE_VOLUME_UP" in framework_patch,
        "global double-Volume-Up rule is missing")
require("org.ifruit.os.action.TOGGLE_INTERNET" in framework_patch,
        "framework does not request the connectivity receiver")
require("SingleKeyGestureDetector.SingleKeyRule" in framework_patch,
        "framework patch does not use the platform gesture detector")

script = ROOT / "rom/scripts/apply-ginkgo-integration.sh"
require(script.is_file(), "product/framework integration script is missing")
script_text = script.read_text(encoding="utf-8")
require('frameworks/base' in script_text and 'git -C "$FRAMEWORK_TREE" apply' in script_text,
        "integration script does not apply the framework patch")
require('git -C "$DEVICE_TREE" apply' in script_text,
        "integration script does not apply the device patch")

print("ROM integration metadata checks passed.")
