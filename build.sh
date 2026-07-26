#!/usr/bin/env sh
set -eu
ROOT="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
BUILD="$ROOT/build/manual"
rm -rf "$BUILD"
mkdir -p "$BUILD/classes" "$ROOT/build/libs"
javac --release 21 -encoding UTF-8 \
  -d "$BUILD/classes" \
  "$ROOT/tools/src/main/java/com/inclunav/tools/CompatibilityBuilder.java"
java -cp "$BUILD/classes" com.inclunav.tools.CompatibilityBuilder \
  "$ROOT/original/FreeLife-0.1.29-original.jar" \
  "$ROOT/src/main/resources/plugin.yml" \
  "$ROOT/build/libs/FreeLife-0.1.30-Spigot-1.21.1.jar"
