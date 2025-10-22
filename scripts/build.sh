#!/usr/bin/env bash
set -euo pipefail
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OUT_MAIN="$PROJECT_DIR/out/main"
OUT_TEST="$PROJECT_DIR/out/test"
rm -rf "$PROJECT_DIR/out"
mkdir -p "$OUT_MAIN" "$OUT_TEST"
find "$PROJECT_DIR/src/main/java" -name "*.java" -print0 | xargs -0 javac -d "$OUT_MAIN"
find "$PROJECT_DIR/src/test/java" -name "*.java" -print0 | xargs -0 javac -cp "$OUT_MAIN" -d "$OUT_TEST"
