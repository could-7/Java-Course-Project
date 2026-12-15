#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
OUT_MAIN="$PROJECT_ROOT/out/main"
RESOURCES_DIR="$PROJECT_ROOT/resources"
JAR_PATH="$PROJECT_ROOT/out/tactical-tank-arena.jar"
MAIN_CLASS="com.tankarena.TankArenaApplication"
MAIN_CLASS_FILE="$OUT_MAIN/com/tankarena/TankArenaApplication.class"

"$SCRIPT_DIR/build.sh"

if [[ ! -f "$MAIN_CLASS_FILE" ]]; then
    echo "Error: $MAIN_CLASS has not been compiled yet. Cannot package JAR." >&2
    exit 1
fi

if ! command -v jar >/dev/null 2>&1; then
    echo "Error: jar not found. Please install JDK 17+ and ensure it is on PATH." >&2
    exit 1
fi

JAR_ARGS=(cfe "$JAR_PATH" "$MAIN_CLASS" -C "$OUT_MAIN" .)

if [[ -d "$RESOURCES_DIR" ]]; then
    mapfile -t RESOURCE_FILES < <(
        cd "$RESOURCES_DIR" && find . -type f -not -name '.*' | sed 's|^\./||' | sort
    )
    if [[ ${#RESOURCE_FILES[@]} -gt 0 ]]; then
        echo "Bundling ${#RESOURCE_FILES[@]} resource file(s) for built-in fallback..."
        for rel_path in "${RESOURCE_FILES[@]}"; do
            JAR_ARGS+=(-C "$RESOURCES_DIR" "$rel_path")
        done
    fi
fi

jar "${JAR_ARGS[@]}"
echo "Packaged JAR: $JAR_PATH"
