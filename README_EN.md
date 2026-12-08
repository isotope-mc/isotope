<img src="./public/image/isotope_5.png" alt="Logo" align="right" width="250">

# isotope
<h4>isotope is a Folia fork with many useful optimizations, configurable vanilla features, and more API supports, and it was designed for survival and anarchy servers</h4>

[![MIT License](https://img.shields.io/github/license/isotope-mc/isotope?style=flat-square)](LICENSE)
[![Issues](https://img.shields.io/github/issues/isotope-mc/isotope?style=flat-square)](https://github.com/isotope-mc/isotope/issues)
![Commit Activity](https://img.shields.io/github/commit-activity/w/isotope-mc/isotope?style=flat-square)
![CodeFactor Grade](https://img.shields.io/codefactor/grade/github/isotope-mc/isotope?style=flat-square)
![GitHub all releases](https://img.shields.io/github/downloads/isotope-mc/isotope/total?style=flat-square)

**English** | [中文](./README.md)

## Features
- Configurable vanilla features
- Tpsbar support
- Linear region file format(from kaiiju)
- Useful optimizations to improve the performance of single threaded region
- More API support for plugin development (W.I.P)

## Download
Any versions are available in the [release](https://github.com/isotope-mc/isotope/releases), also you can build it by yourself through [the following steps](./README_EN.md#build).

## Build
To build a paperclip jar, you need to run the following command. You can find the jar in build/libs(Note: JDK21 is needed)

 ```shell
 ./gradlew applyPatches && ./gradlew createMojmapPaperclipJar
```

## Using API
For gradle:

```kotlin
repositories {
    maven {
        url = "https://maven.nostal.ink/repository/maven-snapshots/"
    }
}

dependencies {
    compileOnly("me.earthme.isotope:isotope-api:1.21.1-R0.1-20241001.135225-1")
}
 ```

For maven

```xml
<repositories>
    <repository>
        <id>nostal</id>
        <url>https://maven.nostal.ink/repository/maven-snapshots/</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>me.earthme.isotope</groupId>
        <artifactId>isotope-api</artifactId>
        <version>1.21.1-R0.1-20241001.135225-1</version>
    </dependency>
</dependencies>
```

## Contact
> If you are interested in this project or have any issue, feel free to ask us.

**GitHub Issues: [Click to go](https://github.com/isotope-mc/isotope/issues)**

## About Issue
When you meet any problems, just ask us, we will do our best to solve it, but remember to state your problem clear and provide enough logs etc.</br>

## Pull Requests
See [Contributing](./docs/CONTRIBUTING_EN.md)

## BStats
![bStats](https://bstats.org/signatures/server-implementation/isotope.svg "bStats")

## Please ⭐star us!
<a href="https://star-history.com/#isotope-mc/isotope&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=isotope-mc/isotope&type=Date&theme=dark" />
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=isotope-mc/isotope&type=Date" />
    <img alt="Star History Chart" src="https://api.star-history.com/svg?repos=isotope-mc/isotope&type=Date" />
  </picture>
</a>
