<img src="./public/image/Isotope_5.png" alt="Logo" align="right" width="250">

# isotope

<h4>isotope is a folia fork with many useful optimizations, configurable vanilla features, and more API supports, and it was designed for survival and anarchy servers</h4>

**English** | [中文](./README_CN.md)

[![MIT License](https://img.shields.io/github/license/isotope-mc/isotope?style=flat-square)](LICENSE)
[![Issues](https://img.shields.io/github/issues/isotope-mc/isotope?style=flat-square)](https://github.com/isotope-mc/isotope/issues)
![Commit Activity](https://img.shields.io/github/commit-activity/w/isotope-mc/isotope?style=flat-square)
![CodeFactor Grade](https://img.shields.io/codefactor/grade/github/isotope-mc/isotope?style=flat-square)
![GitHub all releases](https://img.shields.io/github/downloads/isotope-mc/isotope/total?style=flat-square)

## Features
 - Configurable vanilla features
 - Tpsbar support
 - Linear region file format(from kaiiju)
 - Useful optimizations to improve the performance of single threaded region
 - More API support for plugin development (W.I.P)

## Download
Any versions are available in the [release](https://github.com/isotope-mc/isotope/releases), also you can build it by yourself through the following steps.

## Build
To build a paperclip jar, you need to run the following command. You can find the jar in build/libs(Note: JDK17 is needed)
 ```shell
 ./gradlew applyPatches && ./gradlew createReobfPaperclipJar
```
## Using API
For gradle:
```kotlin
dependencies {
    compileOnly("me.earthme.isotope:isotope-api:1.20.2-R0.1-SNAPSHOT")
}
 ```
For maven
```xml
<dependency>
  <groupId>me.earthme.isotope</groupId>
  <artifactId>isotope-api</artifactId>
  <version>1.20.2-R0.1-SNAPSHOT</version>
</dependency>
```

## BStats
![bStats](https://bstats.org/signatures/server-implementation/isotope.svg "bStats")
