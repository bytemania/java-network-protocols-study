#!/usr/bin/env bash
# Compares EchoServer (sequential) vs VirtualThreadEchoServer (concurrent) using TwoClients.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
CLASSES="$ROOT/chapter01-network/build/classes/java/main"
PORT_SEQ="${1:-7074}"
PORT_VT="${2:-7076}"
SERVER_PID=""

stop_server() {
    if [[ -n "$SERVER_PID" ]]; then
        kill "$SERVER_PID" 2>/dev/null || true
        wait "$SERVER_PID" 2>/dev/null || true
        SERVER_PID=""
    fi
}
trap stop_server EXIT

"$ROOT/gradlew" -p "$ROOT" :chapter01-network:classes -q

echo "=== Against EchoServer (one client at a time, port $PORT_SEQ) ==="
java -cp "$CLASSES" com.net.ch1.EchoServer "$PORT_SEQ" >/dev/null &
SERVER_PID=$!
sleep 0.4
java -cp "$CLASSES" com.net.ch1.TwoClients "$PORT_SEQ"
stop_server

echo
echo "=== Against VirtualThreadEchoServer (one virtual thread per client, port $PORT_VT) ==="
java -cp "$CLASSES" com.net.ch1.VirtualThreadEchoServer "$PORT_VT" >/dev/null &
SERVER_PID=$!
sleep 0.4
java -cp "$CLASSES" com.net.ch1.TwoClients "$PORT_VT"
stop_server
