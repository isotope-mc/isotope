#!/bin/sh
echo "Generating sources for MaplePile"
cd MaplePile
sh gen_sources.sh
cd ../
echo "Setting up projects"
./gradlew --refresh-dependencies --stacktrace --info applyAllPatches
echo "Building"
./gradlew --refresh-dependencies createPaperclipJar