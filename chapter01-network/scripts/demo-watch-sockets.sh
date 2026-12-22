#!/usr/bin/env bash
# Inspects listening, established, and TIME_WAIT sockets with lsof and netstat/ss (Listing ch1-lsof).
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
CLASSES="$ROOT/chapter01-network/build/classes/java/main"
PORT="${1:-7073}"
PIDS=()

cleanup() {
    for pid in "${PIDS[@]:-}"; do
        kill "$pid" 2>/dev/null || true
        wait "$pid" 2>/dev/null || true
    done
}
trap cleanup EXIT

"$ROOT/gradlew" -p "$ROOT" :chapter01-network:classes -q

java -cp "$CLASSES" com.net.ch1.EchoServer "$PORT" >/dev/null &
PIDS+=($!)
sleep 0.4

# Create one short-lived connection first so TIME_WAIT appears
printf 'first\n' | nc -w 1 127.0.0.1 "$PORT" >/dev/null

# Keep a second nc client connected while we inspect sockets
(sleep 3) | nc 127.0.0.1 "$PORT" >/dev/null &
PIDS+=($!)
sleep 0.4

echo "=== lsof -iTCP:$PORT -n -P ==="
lsof -iTCP:"$PORT" -n -P || true

echo
if command -v ss >/dev/null 2>&1; then
    echo "=== ss -tan sport = :$PORT or dport = :$PORT ==="
    ss -tan "( sport = :$PORT or dport = :$PORT )" || true
else
    echo "=== netstat -an -p tcp | grep '\\.$PORT ' ==="
    netstat -an -p tcp | grep "\.$PORT " || true
fi
