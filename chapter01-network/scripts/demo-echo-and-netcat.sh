#!/usr/bin/env bash
# Demonstrates EchoServer, EchoClient, and interop with netcat (Listings ch1-run, ch1-nc).
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
CLASSES="$ROOT/chapter01-network/build/classes/java/main"
PORT="${1:-7071}"
NC_PORT="${2:-7072}"
PIDS=()

cleanup() {
    for pid in "${PIDS[@]:-}"; do
        kill "$pid" 2>/dev/null || true
        wait "$pid" 2>/dev/null || true
    done
}
trap cleanup EXIT

"$ROOT/gradlew" -p "$ROOT" :chapter01-network:classes -q

echo "=== 1. EchoServer + EchoClient (port $PORT) ==="
java -cp "$CLASSES" com.net.ch1.EchoServer "$PORT" &
PIDS+=($!)
sleep 0.4

java -cp "$CLASSES" com.net.ch1.EchoClient 127.0.0.1 "$PORT" "hello, network" "second line"

echo
echo "=== 2. netcat as a client of EchoServer ==="
printf 'from netcat\n' | nc -w 1 127.0.0.1 "$PORT"

echo
echo "=== 3. netcat as a server for EchoClient (port $NC_PORT) ==="
(printf 'hello from netcat\n' | nc -l 127.0.0.1 "$NC_PORT") &
NC_PID=$!
PIDS+=("$NC_PID")
sleep 0.3

java -cp "$CLASSES" com.net.ch1.EchoClient 127.0.0.1 "$NC_PORT" "hello from Java"
wait "$NC_PID" 2>/dev/null || true
