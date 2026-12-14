#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
build=$(mktemp -d); trap 'rm -rf "$build"' EXIT
javac -d "$build" app/src/main/java/com/atlas/network/Metrics.java app/src/main/java/com/atlas/network/Probe.java tests/MetricsTest.java tests/ProbeTest.java
java -cp "$build" MetricsTest
java -cp "$build" ProbeTest