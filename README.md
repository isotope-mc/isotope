<img src="./public/image/isotope_5.png" alt="Logo" align="right" width="250">

# isotope
<h4>isotope 是一个基于Folia的分支，具有许多有用的优化、可配置的原版特性和更多的API支持，它专为生存和无政府服务器设计</h4>

![Created At](https://img.shields.io/github/created-at/fuzhulike/isotope?style=flat-square)
[![License](https://img.shields.io/github/license/fuzhulike/isotope?style=flat-square)](LICENSE.md)
[![Issues](https://img.shields.io/github/issues/fuzhulike/isotope?style=flat-square)](https://github.com/fuzhulike/isotope/issues)
![Commit Activity](https://img.shields.io/github/commit-activity/w/fuzhulike/isotope?style=flat-square)
![CodeFactor Grade](https://img.shields.io/codefactor/grade/github/fuzhulike/isotope?style=flat-square)
![GitHub all releases](https://img.shields.io/github/downloads/fuzhulike/isotope/total?style=flat-square)
![Repo contributors](https://img.shields.io/github/contributors/fuzhulike/isotope?style=flat-square)

[English](./README_EN.md) | **中文**

## 特性
- 可配置的原版特性
- Tpsbar 支持
- 针对folia bug的一些修复
- linear和b_linear(linear的重新实现)存档格式支持
- 更多的插件开发API支持（进行中）

## 下载
任何版本都可以在 [Release](https://github.com/fuzhulike/isotope/releases) 中找到，你也可以通过[以下步骤](./README.md#构建)自己构建。

## 构建
要构建一个paperclip jar，你需要运行以下命令。你可以在build/libs中找到jar（注意：需要`JDK21`）

 ```shell
 ./gradlew applyAllPatches && ./gradlew createMojmapPaperclipJar
```

## 使用API
使用 Gradle:

```kotlin
repositories {
    maven {
        url = "https://repo.menthamc.com/repository/maven-public/"
    }
}

dependencies {
    compileOnly("me.earthme.isotope:isotope-api:$VERSION")
}
 ```

使用 Maven

```xml
<repositories>
    <repository>
        <id>menthamc</id>
        <url>https://repo.menthamc.com/repository/maven-public/</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>me.earthme.isotope</groupId>
        <artifactId>isotope-api</artifactId>
        <version>$VERSION</version>
    </dependency>
</dependencies>
```

## 联系方式
> 如果您对这个项目感兴趣或有任何问题，请随时向我们提问。

**GitHub Issues: [点击进入](https://github.com/fuzhulike/isotope/issues)**


## 关于 Issue
当您遇到任何问题时，请向我们提问，我们将尽力解决，但请记得清楚地描述您的问题并提供足够的日志等信息。

## 贡献代码
可查看 [Contributing](./docs/CONTRIBUTING.md)

## BStats
![bStats](https://bstats.org/signatures/server-implementation/isotope.svg "bStats")

## 特别感谢
<b>感谢[LegacyLands](https://github.com/LegacyLands)对本项目的赞助,如果你想开发一些跨folia/非folia平台的插件,[legacy-lands-library](https://github.com/LegacyLands/legacy-lands-library/)将会是个不错的lib</b>

![legacy-lands-logo](public/image/legacy-lands-logo.png)

---
![rain-yun-logo](public/image/rain-yun.png)

国际多线路选择,配套云存储 — 购买服务后七天内不满意可以申请退订,强大的技术支持团队和高在线率客服.雨云云服务器,用稳定和性价比,助力您快速上云.
点击[这里](https://www.rainyun.com/aiyuyun_)前往雨云

## 请给我们一个 ⭐Star！
> 你的每一个免费的 ⭐Star 就是我们每一个前进的动力。

<a href="https://star-history.com/#fuzhulike/isotope&isotopeMC/Lophine&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=fuzhulike/isotope%2CisotopeMC/Lophine&type=Date&theme=dark" />
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=fuzhulike/isotope%2CisotopeMC/Lophine&type=Date" />
    <img alt="Star历史表" src="https://api.star-history.com/svg?repos=fuzhulike/isotope%2CisotopeMC/Lophine&type=Date" />
  </picture>
</a>
