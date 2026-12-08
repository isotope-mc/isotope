#!/bin/sh
./gradlew --no-configuration-cache --refresh-dependencies applyAllPatches
./gradlew --no-configuration-cache --refresh-dependencies createMojmapPaperclipJar
