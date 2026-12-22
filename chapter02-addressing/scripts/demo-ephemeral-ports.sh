#!/usr/bin/env bash
# Prints the OS ephemeral port range and runs EphemeralPorts (Listing ch2-ports-output).
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
CLASSES="$ROOT/chapter02-addressing/build/classes/java/main"

"$ROOT/gradlew" -p "$ROOT" :chapter02-addressing:classes -q

if command -v sysctl >/dev/null 2>&1 && sysctl -n net.inet.ip.portrange.first >/dev/null 2>&1; then
    sysctl net.inet.ip.portrange.first net.inet.ip.portrange.last
elif [[ -r /proc/sys/net/ipv4/ip_local_port_range ]]; then
    echo "ip_local_port_range: $(cat /proc/sys/net/ipv4/ip_local_port_range)"
fi

java -cp "$CLASSES" com.net.ch2.EphemeralPorts
