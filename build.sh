#!/usr/bin/env sh
set -eu
ROOT="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
# Report every absent build input before touching the build directory.
missing=0
for input in \
  original/FreeLife-0.1.29-original.jar \
  tools/src/main/java/com/inclunav/tools/CompatibilityBuilder.java \
  src/main/resources/plugin.yml
do
  if [ ! -f "$ROOT/$input" ]; then
    printf 'Missing build input: %s\n' "$input" >&2
    missing=1
  fi
done
if [ "$missing" -ne 0 ]; then
  printf '%s\n' 'Restore the authorized compatibility source package before rebuilding (see README.md).' >&2
  exit 1
fi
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
