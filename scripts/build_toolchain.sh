#!/bin/sh
set -e

# Assemble a local Maven repository layout from CI artifacts of the two plugin repos
# (Hyacinthusweight / Hyacinthusclip). This removes the dependency on includeBuild
# and on the private Maven repository: the same jars the plugin repos upload to
# GitHub Actions artifacts are consumed here directly.
#
# Usage:
#   WEIGHT_DIR=<dir> CLIP_DIR=<dir> ./scripts/build_toolchain.sh
#
# Directory layout of the input artifacts (uploaded from their own workflow runs):
#   Hyacinthusweight (hyacinthusweight-build):
#     hyacinthusweight-core/build/libs/hyacinthusweight-core-<version>.jar
#     hyacinthusweight-userdev/build/libs/hyacinthusweight-userdev-<version>.jar
#     paperweight-lib/build/libs/paperweight-lib-<version>.jar
#   Hyacinthusclip (hyacinthusclip-build):
#     build/libs/hyacinthusclip-<version>.jar

REPO_ROOT=$(cd "$(dirname "$0")/.." && pwd -P)
WEIGHT_DIR=${WEIGHT_DIR:-"$REPO_ROOT/.toolchain/hyacinthusweight"}
CLIP_DIR=${CLIP_DIR:-"$REPO_ROOT/.toolchain/hyacinthusclip"}
OUT_DIR=${OUT_DIR:-"$REPO_ROOT/maven-repo"}

WEIGHT_VERSION=${WEIGHT_VERSION:-2.0.7}
CLIP_VERSION=${CLIP_VERSION:-3.0.15-SNAPSHOT}

WEIGHT_GROUP_PATH="moe/isotopemc/hyacinthusweight"
WEIGHT_GROUP="moe.isotopemc.hyacinthusweight"

CORE_MODULE="hyacinthusweight-core"
USERDEV_MODULE="hyacinthusweight-userdev"
LIB_MODULE="paperweight-lib"

info() {
    echo "[build_toolchain] $*"
}

die() {
    echo "[build_toolchain] ERROR: $*" >&2
    exit 1
}

# Find exactly one jar with the given file name under a directory.
find_jar() {
    _dir=$1
    _name=$2
    _found=$(find "$_dir" -type f -name "$_name" | head -n 1)
    if [ -z "$_found" ]; then
        die "jar not found: $_name under $_dir"
    fi
    echo "$_found"
}

write_pom() {
    _dir=$1
    _groupId=$2
    _artifactId=$3
    _version=$4
    _description=$5
    cat > "$_dir/$_artifactId-$_version.pom" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<project xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd" xmlns="http://maven.apache.org/POM/4.0.0"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
  <modelVersion>4.0.0</modelVersion>
  <groupId>$_groupId</groupId>
  <artifactId>$_artifactId</artifactId>
  <version>$_version</version>
  <name>$_artifactId</name>
  <description>$_description</description>
  <url>https://github.com/isotope-mc</url>
</project>
EOF
}

write_marker_pom() {
    _dir=$1
    _pluginId=$2
    _version=$3
    _depGroup=$4
    _depArtifact=$5
    _markerArtifact="$_pluginId.gradle.plugin"
    mkdir -p "$_dir"
    cat > "$_dir/$_markerArtifact-$_version.pom" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<project xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd" xmlns="http://maven.apache.org/POM/4.0.0"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
  <modelVersion>4.0.0</modelVersion>
  <groupId>$_pluginId</groupId>
  <artifactId>$_markerArtifact</artifactId>
  <version>$_version</version>
  <packaging>pom</packaging>
  <dependencies>
    <dependency>
      <groupId>$_depGroup</groupId>
      <artifactId>$_depArtifact</artifactId>
      <version>$_version</version>
    </dependency>
  </dependencies>
</project>
EOF
}

write_metadata() {
    _dir=$1
    _groupId=$2
    _artifactId=$3
    _version=$4
    cat > "$_dir/maven-metadata.xml" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<metadata>
  <groupId>$_groupId</groupId>
  <artifactId>$_artifactId</artifactId>
  <versioning>
    <latest>$_version</latest>
    <release>$_version</release>
    <versions>
      <version>$_version</version>
    </versions>
    <lastUpdated>$(date -u +%Y%m%d%H%M%S)</lastUpdated>
  </versioning>
</metadata>
EOF
}

rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

if [ ! -d "$WEIGHT_DIR" ]; then
    die "weight artifact directory not found: $WEIGHT_DIR (set WEIGHT_DIR)"
fi
if [ ! -d "$CLIP_DIR" ]; then
    die "clip artifact directory not found: $CLIP_DIR (set CLIP_DIR)"
fi

# ---------------------------------------------------------------
# Hyacinthusweight
# ---------------------------------------------------------------
_W=${OUT_DIR}/$WEIGHT_GROUP_PATH

CORE_JAR=$(find_jar "$WEIGHT_DIR" "$CORE_MODULE-$WEIGHT_VERSION.jar")
_LIB_JAR=$(find_jar "$WEIGHT_DIR" "$LIB_MODULE-$WEIGHT_VERSION.jar")
USERDEV_JAR=$(find_jar "$WEIGHT_DIR" "$USERDEV_MODULE-$WEIGHT_VERSION.jar")

# 1. module jars
for _mod in "$CORE_MODULE" "$USERDEV_MODULE" "$LIB_MODULE"; do
    mkdir -p "$_W/$_mod/$WEIGHT_VERSION"
    case "$_mod" in
        "$CORE_MODULE") cp "$CORE_JAR" "$_W/$_mod/$WEIGHT_VERSION/$_mod-$WEIGHT_VERSION.jar" ;;
        "$USERDEV_MODULE") cp "$USERDEV_JAR" "$_W/$_mod/$WEIGHT_VERSION/$_mod-$WEIGHT_VERSION.jar" ;;
        "$LIB_MODULE") cp "$_LIB_JAR" "$_W/$_mod/$WEIGHT_VERSION/$_mod-$WEIGHT_VERSION.jar" ;;
    esac
    write_pom "$_W/$_mod/$WEIGHT_VERSION" "$WEIGHT_GROUP" "$_mod" "$WEIGHT_VERSION" "Hyacinthusweight Gradle toolchain"
    write_metadata "$_W/$_mod" "$WEIGHT_GROUP" "$_mod" "$WEIGHT_VERSION"
done

# 2. plugin markers (pluginId -> implementation module)
write_marker_pom "$_W/patcher/moe.isotopemc.hyacinthusweight.patcher.gradle.plugin/$WEIGHT_VERSION" "moe.isotopemc.hyacinthusweight.patcher" "$WEIGHT_VERSION" "$WEIGHT_GROUP" "$CORE_MODULE"
write_marker_pom "$_W/core/moe.isotopemc.hyacinthusweight.core.gradle.plugin/$WEIGHT_VERSION" "moe.isotopemc.hyacinthusweight.core" "$WEIGHT_VERSION" "$WEIGHT_GROUP" "$CORE_MODULE"
write_marker_pom "$_W/userdev/moe.isotopemc.hyacinthusweight.userdev.gradle.plugin/$WEIGHT_VERSION" "moe.isotopemc.hyacinthusweight.userdev" "$WEIGHT_VERSION" "$WEIGHT_GROUP" "$USERDEV_MODULE"

for _marker in patcher core userdev; do
    write_metadata "$_W/$_marker/moe.isotopemc.hyacinthusweight.$_marker.gradle.plugin" "moe.isotopemc.hyacinthusweight.$_marker" "moe.isotopemc.hyacinthusweight.$_marker.gradle.plugin" "$WEIGHT_VERSION"
done

info "hyacinthusweight -> $OUT_DIR/$WEIGHT_GROUP_PATH"

# ---------------------------------------------------------------
# Hyacinthusclip
# ---------------------------------------------------------------
_C=${OUT_DIR}/moe/isotopemc/hyacinthusclip
CLIP_JAR=$(find_jar "$CLIP_DIR" "hyacinthusclip-$CLIP_VERSION.jar")

mkdir -p "$_C"
mkdir -p "$_C/$CLIP_VERSION"
cp "$CLIP_JAR" "$_C/$CLIP_VERSION/hyacinthusclip-$CLIP_VERSION.jar"
write_pom "$_C/$CLIP_VERSION" "moe.isotopemc" "hyacinthusclip" "$CLIP_VERSION" "Launcher for the isotope Minecraft server"
write_metadata "$_C" "moe.isotopemc" "hyacinthusclip" "$CLIP_VERSION"

info "hyacinthusclip -> $OUT_DIR/moe/isotopemc/hyacinthusclip"

info "local maven repo assembled at $OUT_DIR"