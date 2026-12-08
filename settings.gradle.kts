pluginManagement {
    val weightVersion: String by settings

    repositories {
        gradlePluginPortal()
        mavenLocal()
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://repo.bacteriawa.com/repository/maven-public/")
        maven("https://repo.bacteriawa.com/repository/maven-releases/")
        maven("https://repo.bacteriawa.com/repository/maven-snapshots/")
    }

    plugins {
        id("moe.isotopemc.hyacinthusweight.patcher") version weightVersion
        id("moe.isotopemc.hyacinthusweight.core") version weightVersion
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "isotope"

for (name in listOf("isotope-api", "isotope-server")) {
    include(name)
    file(name).mkdirs()
}

optionalInclude("test-plugin")
optionalInclude("isotope-generator")

fun optionalInclude(name: String, op: (ProjectDescriptor.() -> Unit)? = null) {
    val settingsFile = file("$name.settings.gradle.kts")
    if (settingsFile.exists()) {
        apply(from = settingsFile)
        findProject(":$name")?.let { op?.invoke(it) }
    } else {
        settingsFile.writeText(
            """
            // Uncomment to enable the '$name' project
            // include(":$name")

            """.trimIndent()
        )
    }
}

gradle.lifecycle.beforeProject {
    val mcVersion = providers.gradleProperty("mcVersion").get().trim()
    val isotopeVersionChannel = providers.gradleProperty("channel").get().trim()
    val isotopeBuildNumber = providers.environmentVariable("BUILD_NUMBER").orNull?.trim()?.toInt()
    val versionString = if (isotopeBuildNumber == null) {
        "$mcVersion.local-SNAPSHOT"
    } else {
        "$mcVersion.build.$isotopeBuildNumber-${isotopeVersionChannel.lowercase()}"
    }
    version = versionString
}

include("MaplePile")

includeBuild("hyacinthusclip") {
    dependencySubstitution {
        substitute(module("moe.isotopemc:hyacinthusclip")).using(project(":"))
    }
}
