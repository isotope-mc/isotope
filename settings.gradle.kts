pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenLocal()
        maven("https://repo.papermc.io/repository/maven-public/")
    }
    includeBuild("hyacinthusweight")
    plugins {
        id("moe.isotopemc.hyacinthusweight.patcher")
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.9.0"
}

rootProject.name = "isotope"

include("isotope-api")
include("isotope-server")

includeBuild("hyacinthusclip") {
    dependencySubstitution {
        substitute(module("moe.isotopemc:hyacinthusclip")).using(project(":"))
    }
}