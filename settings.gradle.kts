pluginManagement {
    val weightVersion: String by settings
    repositories {
        gradlePluginPortal()
        maven(uri("maven-repo"))
        mavenLocal()
        maven("https://repo.papermc.io/repository/maven-public/")
    }
    plugins {
        id("moe.isotopemc.hyacinthusweight.patcher") version weightVersion
        id("moe.isotopemc.hyacinthusweight.core") version weightVersion
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.9.0"
}

rootProject.name = "isotope"

include("isotope-api")
include("isotope-server")