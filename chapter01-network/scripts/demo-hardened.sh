#!/usr/bin/env bash
# Tests HardenedEchoServer with a short line, a 2000-byte line, and an idle client (Listing ch1-hardened-output).
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
CLASSES="$ROOT/chapter01-network/build/classes/java/main"
PORT="${1:-7075}"
SERVER_PID=""

cleanup() {
    if [[ -n "$SERVER_PID" ]]; then
        kill "$SERVER_PID" 2>/dev/null || true
        wait "$SERVER_PID" 2>/dev/null || true
    fi
}
trap cleanup EXIT

"$ROOT/gradlew" -p "$ROOT" :chapter01-network:classes -q

echo "=== Starting HardenedEchoServer on port $PORT ==="
java -cp "$CLASSES" com.net.ch1.HardenedEchoServer "$PORT" &
SERVER_PID=$!
sleep 0.4

echo "=== 1. Short line ==="
printf 'short line\n' | nc -w 1 127.0.0.1 "$PORT"

echo "=== 2. 2000-byte line (exceeds 1024-byte limit) ==="
{ head -c 2000 /dev/zero | tr '\0' a; printf '\n'; } | nc -w 1 127.0.0.1 "$PORT" || true

echo "=== 3. Idle client (waits 12s; server drops after 10s) ==="
(sleep 12) | nc 127.0.0.1 "$PORT" || true
sleep 0.2
