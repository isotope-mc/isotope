pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenLocal()
        maven("https://repo.papermc.io/repository/maven-public/")
    }

    includeBuild("hyacinthusweight")

    plugins {
        id("moe.luminolmc.hyacinthusweight.patcher")
        id("moe.luminolmc.hyacinthusweight.core")
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "isotope"

include("isotope-api")
include("isotope-server")

includeBuild("hyacinthusclip") {
    dependencySubstitution {
        substitute(module("moe.luminolmc:hyacinthusclip")).using(project(":"))
    }
}
