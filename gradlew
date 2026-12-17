#!/bin/bash
# Windows Gradle wrapper for Git Bash/MSYS
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
exec "$SCRIPT_DIR/gradlew.bat" "$@"
