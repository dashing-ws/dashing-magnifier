#!/usr/bin/env bash
# Regression guard for the v1.0.1 launch crash.
#
# Room instantiates its generated `<Database>_Impl` class reflectively via
# Class.newInstance(). room-runtime 2.2.5 (pulled in transitively by
# glance-appwidget -> glance -> work-runtime 2.7.1) ships this consumer rule:
#
#     -keep class * extends androidx.room.RoomDatabase
#
# which preserves the class but NOT its no-arg constructor. R8 9.x shrinks the
# constructor away, so Class.newInstance() throws InstantiationException and the
# process dies during Application bind:
#
#     Unable to get provider androidx.startup.InitializationProvider
#     -> Failed to create an instance of androidx.work.impl.WorkDatabase
#
# Newer room-runtime fixed its own rule to `{ void <init>(); }`. This script
# asserts R8 did not strip a constructor from any generated *_Impl class, so the
# crash cannot silently come back on a future AGP/R8/Glance bump.
#
# Run after a release build:  ./gradlew :app:assembleRelease && scripts/verify-release-shrink.sh
set -uo pipefail

USAGE="${1:-app/build/outputs/mapping/release/usage.txt}"

if [ ! -f "$USAGE" ]; then
  echo "FAIL: $USAGE not found — run './gradlew :app:assembleRelease' first." >&2
  exit 2
fi

# usage.txt lists what R8 REMOVED: a class line, then indented removed members.
# Flag any removed constructor belonging to a generated *_Impl class.
STRIPPED="$(awk '
  /^[^[:space:]]/ { cls = $0; sub(/:$/, "", cls); next }
  /<init>\(/      { if (cls ~ /_Impl$/) { m = $0; sub(/^[[:space:]]+/, "", m); print cls "  ->  " m } }
' "$USAGE" | sort -u)"

if [ -n "$STRIPPED" ]; then
  echo "FAIL: R8 stripped constructors from generated Room *_Impl classes."
  echo "      These are instantiated reflectively and will crash at startup."
  echo
  echo "$STRIPPED" | sed 's/^/      /'
  echo
  echo "      Fix: keep the constructor in app/proguard-rules.pro:"
  echo "        -keep class * extends androidx.room.RoomDatabase { void <init>(); }"
  exit 1
fi

echo "PASS: no generated *_Impl constructors were stripped by R8."
exit 0
