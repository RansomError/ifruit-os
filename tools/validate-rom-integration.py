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
require('srcs: ["app/src/main/java/**/*.kt"]' in bp, "Kotlin source glob is missing")
require('asset_dirs: ["app/src/main/assets"]' in bp, "site assets are not packaged")
require("platform_apis: true" in bp, "platform APIs are not enabled")
require('certificate: "platform"' in bp, "platform signing is not configured")
require("privileged: true" in bp and "system_ext_specific: true" in bp,
        "app is not configured as a privileged system_ext app")

manifest = ET.parse(ROOT / "app/src/main/AndroidManifest.xml").getroot()
require(manifest.attrib.get("package") == "org.ifruit.os",
        "Android manifest package must match the Kotlin namespace")
require(manifest.find("application/activity") is not None, "HOME activity is missing")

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

patch = (ROOT / "rom/patches/device-xiaomi-ginkgo-lineage_ginkgo.mk.patch").read_text(
    encoding="utf-8"
)
require("device/xiaomi/ginkgo/device.mk" in patch, "patch context no longer matches ginkgo tree")
require("packages/apps/ifruit-os/product.mk" in patch, "patch does not include product.mk")

script = ROOT / "rom/scripts/apply-ginkgo-integration.sh"
require(script.is_file(), "product integration script is missing")
print("ROM integration metadata checks passed.")
