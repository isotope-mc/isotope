<img src="./public/image/Luminol_5.png" alt="Logo" align="right" width="250">

# Luminol

<h4>Luminol is a folia fork with many useful optimizations, configurable vanilla features, and more API supports, and it was designed for survival and anarchy servers</h4>

**English** | [中文](./README_CN.md)

[![MIT License](https://img.shields.io/github/license/fuzhulike/luminol?style=flat-square)](LICENSE)
[![Issues](https://img.shields.io/github/issues/fuzhulike/luminol?style=flat-square)](https://github.com/fuzhulike/luminol/issues)
![Commit Activity](https://img.shields.io/github/commit-activity/w/fuzhulike/luminol?style=flat-square)
![CodeFactor Grade](https://img.shields.io/codefactor/grade/github/fuzhulike/luminol?style=flat-square)
![GitHub all releases](https://img.shields.io/github/downloads/fuzhulike/luminol/total?style=flat-square)

## Features
 - Configurable vanilla features
 - Tpsbar support
 - Linear region file format(from kaiiju)
 - Useful optimizations to improve the performance of single threaded region
 - More API support for plugin development (W.I.P)

## Download
Any versions are available in the [release](https://github.com/fuzhulike/luminol/releases), also you can build it by yourself through the following steps.

## Build
To build a paperclip jar, you need to run the following command. You can find the jar in build/libs(Note: JDK17 is needed)
 ```shell
 ./gradlew applyPatches && ./gradlew createReobfPaperclipJar
```
## Using API
For gradle:
```kotlin
dependencies {
    compileOnly("me.earthme.luminol:luminol-api:1.20.2-R0.1-SNAPSHOT")
}
 ```
For maven
```xml
<dependency>
  <groupId>me.earthme.luminol</groupId>
  <artifactId>luminol-api</artifactId>
  <version>1.20.2-R0.1-SNAPSHOT</version>
</dependency>
```

## BStats
![bStats](https://bstats.org/signatures/server-implementation/Luminol.svg "bStats")
