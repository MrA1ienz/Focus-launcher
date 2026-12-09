#!/bin/bash

# Gradle wrapper script for FocusLauncher
# Points to the extracted Gradle 9.9.3 in ~/Android/gradle-9.9.3

GRADLE_HOME="$HOME/Android/gradle-9.9.3"

if [ ! -d "$GRADLE_HOME" ]; then
    echo "Gradle wrapper: Gradle installation not found at $GRADLE_HOME"
    exit 1
fi

# Set JVM options
if [ -z "$JVM_OPTS" ]; then
    JVM_OPTS="-Xmx2048m"
fi

# Set Gradle user home
if [ -z "$GRADLE_USER_HOME" ]; then
    export GRADLE_USER_HOME="$HOME/.gradle"
fi

# Execute Gradle from the proper location
exec "$GRADLE_HOME/bin/gradle" "$@" "$JVM_OPTS"
