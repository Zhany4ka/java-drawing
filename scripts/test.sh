#!/usr/bin/env sh
# Compile the drawing sources and tests with the local JDK, then run TestRunner.
set -eu

root=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
out="$root/out/test-classes"

rm -rf "$out"
mkdir -p "$out"

sources="$root/*.java $root/tests/*.java"
# shellcheck disable=SC2086
javac -encoding UTF-8 -d "$out" $sources
java -cp "$out" TestRunner
