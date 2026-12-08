#!/bin/sh
set -e

TOOLCHAIN_DIR=${TOOLCHAIN_DIR:-"$HOME/.isotope-toolchain"}
mkdir -p "$TOOLCHAIN_DIR"

BUILD_ARGS="--no-daemon -x test --no-configuration-cache --stacktrace"

# Helper: build authenticated clone URL if GITHUB_TOKEN is available (CI)
clone_url() {
    if [ -n "$GITHUB_TOKEN" ]; then
        echo "https://x-access-token:${GITHUB_TOKEN}@github.com/$1.git"
    else
        echo "https://github.com/$1.git"
    fi
}

# hyacinthusweight 2.0.7 - required by pluginManagement (weightVersion)
if [ ! -d "$TOOLCHAIN_DIR/Hyacinthusweight" ]; then
    echo "==> Cloning Hyacinthusweight"
    git clone --quiet "$(clone_url isotope-mc/Hyacinthusweight)" "$TOOLCHAIN_DIR/Hyacinthusweight"
fi
cd "$TOOLCHAIN_DIR/Hyacinthusweight"
git fetch --quiet --all --force
git checkout --quiet c5a26e9e
# c5a26e9e 的 config-publish.gradle.kts 缺少 isSnapshot 定义，buildSrc 编译会报 Unresolved reference 'isSnapshot'
sed -i 's/val noRelocate = project.hasProperty("disable-relocation")/@Suppress("UNUSED_VARIABLE")\nval isSnapshot = project.version.toString().endsWith("-SNAPSHOT")\nval noRelocate = project.hasProperty("disable-relocation")/' buildSrc/src/main/kotlin/config-publish.gradle.kts
# Rebrand group from moe.isotopemc to moe.isotopemc so plugin ID matches isotope's expectation
sed -i 's/moe\.isotopemc\.hyacinthusweight/moe.isotopemc.hyacinthusweight/g' gradle.properties
sed -i 's/moe\.isotopemc\.hyacinthusweight/moe.isotopemc.hyacinthusweight/g' buildSrc/src/main/kotlin/utils.kt
echo "==> Building Hyacinthusweight 2.0.7"
./gradlew publishToMavenLocal $BUILD_ARGS

# hyacinthusclip 3.0.15-SNAPSHOT - required by isotope-server (clipVersion)
if [ ! -d "$TOOLCHAIN_DIR/Hyacinthusclip" ]; then
    echo "==> Cloning Hyacinthusclip"
    git clone --quiet "$(clone_url isotope-mc/Hyacinthusclip)" "$TOOLCHAIN_DIR/Hyacinthusclip"
fi
cd "$TOOLCHAIN_DIR/Hyacinthusclip"
git fetch --quiet --all --force
git checkout --quiet bcf781a
# foojay-resolver-convention 0.8.0 is incompatible with Gradle 9.2.0 wrapper -> bump to 1.0.0
sed -i 's/org.gradle.toolchains.foojay-resolver-convention") version("0.8.0")/org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"/' settings.gradle.kts
# Rebrand group from moe.isotopemc to moe.isotopemc
sed -i 's/^group = moe\.isotopemc$/group = moe.isotopemc/' gradle.properties
echo "==> Building Hyacinthusclip 3.0.15-SNAPSHOT"
./gradlew publishToMavenLocal $BUILD_ARGS

echo "==> Toolchain build completed"
