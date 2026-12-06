#!/bin/sh
echo "Setting up projects"
./gradlew --stacktrace --refresh-dependencies applyAllPatches
echo "Building"
./gradlew --stacktrace --refresh-dependencies createPaperclipJar