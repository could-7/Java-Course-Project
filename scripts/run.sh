#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
OUT_MAIN="$PROJECT_ROOT/out/main"
MAIN_CLASS="com.tankarena.TankArenaApplication"
MAIN_CLASS_FILE="$OUT_MAIN/com/tankarena/TankArenaApplication.class"

if [[ ! -d "$OUT_MAIN" ]]; then
    "$SCRIPT_DIR/build.sh"
fi

if [[ ! -f "$MAIN_CLASS_FILE" ]]; then
    echo "Error: $MAIN_CLASS has not been compiled yet. Implement TankArenaApplication.java and run ./scripts/build.sh." >&2
    exit 1
fi

if ! command -v java >/dev/null 2>&1; then
    echo "Error: java not found. Please install JDK 17+ and ensure it is on PATH." >&2
    exit 1
fi

cd "$PROJECT_ROOT"
exec java -cp "$OUT_MAIN" "$MAIN_CLASS" "$@"
