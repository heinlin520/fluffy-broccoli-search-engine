# Shared settings for build.sh, test.sh and run.sh. Not meant to be run on its own.

# Always work from the repo root, wherever the script was started from.
cd "$(dirname "${BASH_SOURCE[0]}")/.."

JUNIT_JAR=build/lib/junit-platform-console-standalone-1.11.4.jar

# Java on Windows (Git Bash) separates classpath entries with ';', macOS and Linux use ':'.
case "$(uname -s)" in
    MINGW* | MSYS* | CYGWIN*) SEP=';' ;;
    *) SEP=':' ;;
esac
