<img src="./public/image/isotope_5.png" alt="Logo" align="right" width="250">

# isotope

<h4>isotope 是一个基于folia的分支，具有许多有用的优化、可配置的原版特性和更多的API支持，它专为生存和无政府服务器设计</h4>

[English](./README.md) | **中文**

[![MIT License](https://img.shields.io/github/license/isotope-mc/isotope?style=flat-square)](LICENSE)
[![Issues](https://img.shields.io/github/issues/isotope-mc/isotope?style=flat-square)](https://github.com/isotope-mc/isotope/issues)
![Commit Activity](https://img.shields.io/github/commit-activity/w/isotope-mc/isotope?style=flat-square)
![CodeFactor Grade](https://img.shields.io/codefactor/grade/github/isotope-mc/isotope?style=flat-square)
![GitHub all releases](https://img.shields.io/github/downloads/isotope-mc/isotope/total?style=flat-square)

## 特性
- 可配置的原版特性
- Tpsbar 支持
- 线性区域文件格式 (from kaiiju)
- 对单线程区域性能的优化
- 更多的插件开发API支持（进行中）

## 下载
任何版本都可以在 [release](https://github.com/isotope-mc/isotope/releases), 中找到，您也可以通过以下步骤自己构建。

## 构建
要构建一个paperclip jar，你需要运行以下命令。你可以在build/libs中找到jar（注意：需要JDK17）
 ```shell
 ./gradlew applyPatches && ./gradlew createReobfPaperclipJar
```
## 使用API
使用 Gradle:
```kotlin
dependencies {
    compileOnly("me.earthme.isotope:isotope-api:1.20.2-R0.1-SNAPSHOT")
}
 ```
使用 Maven
```xml
<dependency>
  <groupId>me.earthme.isotope</groupId>
  <artifactId>isotope-api</artifactId>
  <version>1.20.2-R0.1-SNAPSHOT</version>
</dependency>
```

## BStats
![bStats](https://bstats.org/signatures/server-implementation/isotope.svg "bStats")

