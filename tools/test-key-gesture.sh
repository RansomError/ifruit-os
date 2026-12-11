#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OUT="${TMPDIR:-/tmp}/ifruit-key-gesture-tests.jar"
kotlinc   "$ROOT/app/src/main/java/org/ifruit/os/KeyGestureDetector.kt"   "$ROOT/app/src/test/java/org/ifruit/os/KeyGestureDetectorTest.kt"   -include-runtime -d "$OUT"
java -jar "$OUT"
