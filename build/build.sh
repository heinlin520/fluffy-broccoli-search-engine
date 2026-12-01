#!/usr/bin/env bash
# Compiles everything in /main into out/classes.
# Usage: bash build/build.sh
set -euo pipefail
source "$(dirname "${BASH_SOURCE[0]}")/env.sh"

rm -rf out/classes
mkdir -p out/classes
find main -name '*.java' > out/main-sources.txt
# --release 17 keeps the code compatible with Java 17 (what CI uses), even on a newer JDK.
javac --release 17 -encoding UTF-8 -d out/classes @out/main-sources.txt
echo "Build OK: out/classes"
