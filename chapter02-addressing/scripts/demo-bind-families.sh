#!/usr/bin/env bash
# Runs BindFamilies with default dual-stack and with -Djava.net.preferIPv4Stack=true (Listing ch2-bind-output).
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
CLASSES="$ROOT/chapter02-addressing/build/classes/java/main"

"$ROOT/gradlew" -p "$ROOT" :chapter02-addressing:classes -q

echo "=== Default (dual-stack) ==="
java -cp "$CLASSES" com.net.ch2.BindFamilies

echo
echo "=== -Djava.net.preferIPv4Stack=true ==="
java -Djava.net.preferIPv4Stack=true -cp "$CLASSES" com.net.ch2.BindFamilies
