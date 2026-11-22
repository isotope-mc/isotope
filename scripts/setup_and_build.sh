#!/bin/sh
echo "Setting up projects"
./gradlew --no-configuration-cache --refresh-dependencies applyAllPatches
echo "Building"
./gradlew --no-configuration-cache --refresh-dependencies createMojmapPaperclipJar