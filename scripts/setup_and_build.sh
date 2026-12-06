#!/bin/sh
echo "Setting up projects"
./gradlew --stacktrace applyAllPatches
echo "Building"
./gradlew --stacktrace createPaperclipJar