pluginManagement {
    repositories {
        gradlePluginPortal()
        maven(uri("maven-repo"))
        mavenLocal()
        maven("https://repo.papermc.io/repository/maven-public/")
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.9.0"
}

rootProject.name = "isotope"

include("isotope-api")
include("isotope-server")