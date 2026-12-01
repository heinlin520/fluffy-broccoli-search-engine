#!/usr/bin/env bash
# Builds the app, compiles /test and runs the JUnit tests.
# Usage:
#   bash build/test.sh                                          run every test
#   bash build/test.sh --select-class controllers.SearchServiceTest   run only some tests
# Exits with a non-zero code if anything fails to compile or any test fails.
set -euo pipefail
source "$(dirname "${BASH_SOURCE[0]}")/env.sh"

if [ ! -f "$JUNIT_JAR" ]; then
    echo "Missing $JUNIT_JAR. Download it with:" >&2
    echo "  curl -sSfL -o $JUNIT_JAR https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar" >&2
    exit 1
fi

bash build/build.sh

rm -rf out/test-classes
mkdir -p out/test-classes
find test -name '*.java' > out/test-sources.txt
javac --release 17 -encoding UTF-8 -d out/test-classes -cp "out/classes${SEP}${JUNIT_JAR}" @out/test-sources.txt

# JUnit cannot scan for tests and use explicit selectors at the same time.
if [ $# -gt 0 ]; then
    SELECT=("$@")
else
    SELECT=(--scan-class-path out/test-classes)
fi

java -jar "$JUNIT_JAR" execute \
    --class-path "out/classes${SEP}out/test-classes" \
    --fail-if-no-tests \
    "${SELECT[@]}"
