#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
MAIN_SRC="$PROJECT_ROOT/src/main/java"
TEST_SRC="$PROJECT_ROOT/src/test/java"
OUT_MAIN="$PROJECT_ROOT/out/main"
OUT_TEST="$PROJECT_ROOT/out/test"

mkdir -p "$OUT_MAIN" "$OUT_TEST"

mapfile -t MAIN_SOURCES < <(find "$MAIN_SRC" -type f -name '*.java' -size +0c | sort)
if [[ ${#MAIN_SOURCES[@]} -eq 0 ]]; then
    echo "No non-empty Java source files found under src/main/java. Nothing to compile."
    exit 0
fi

if ! command -v javac >/dev/null 2>&1; then
    echo "Error: javac not found. Please install JDK 17+ and ensure it is on PATH." >&2
    exit 1
fi

echo "Compiling ${#MAIN_SOURCES[@]} main source file(s)..."
javac -encoding UTF-8 -d "$OUT_MAIN" "${MAIN_SOURCES[@]}"

mapfile -t TEST_SOURCES < <(find "$TEST_SRC" -type f -name '*.java' -size +0c | sort)
if [[ ${#TEST_SOURCES[@]} -gt 0 ]]; then
    echo "Compiling ${#TEST_SOURCES[@]} test source file(s)..."
    javac -encoding UTF-8 -cp "$OUT_MAIN" -d "$OUT_TEST" "${TEST_SOURCES[@]}"
else
    echo "No non-empty Java test files found under src/test/java. Skipping tests compilation."
fi

echo "Build complete."
