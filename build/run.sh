#!/usr/bin/env bash
# Builds the app and starts it.
# Usage: bash build/run.sh
set -euo pipefail
source "$(dirname "${BASH_SOURCE[0]}")/env.sh"

bash build/build.sh
java -cp out/classes app.App
