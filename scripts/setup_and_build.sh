#!/bin/sh
echo "Generating sources for MaplePile"
cd MaplePile
sh gen_sources.sh
cd ../
echo "Setting up projects"
./gradlew --stacktrace --refresh-dependencies applyAllPatches
echo "Building"
./gradlew --refresh-dependencies createPaperclipJar