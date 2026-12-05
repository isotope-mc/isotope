<div align="center">
  <img src="./public/image/Isotope_5.png" alt="Isotope Logo" width="300">
  
  # Isotope
  
  *专为生存和无政府服务器设计，提供优化、可配置的原版特性和丰富�?API 支持*
  
  ![Created At](https://img.shields.io/github/created-at/isotope-mc/isotope?style=for-the-badge&color=blue)
  [![License](https://img.shields.io/github/license/isotope-mc/isotope?style=for-the-badge&color=green)](LICENSE.md)
  [![Issues](https://img.shields.io/github/issues/isotope-mc/isotope?style=for-the-badge&color=orange)](https://github.com/isotope-mc/isotope/issues)
  
  ![Commit Activity](https://img.shields.io/github/commit-activity/w/isotope-mc/isotope?style=for-the-badge&color=purple)
  ![CodeFactor Grade](https://img.shields.io/codefactor/grade/github/isotope-mc/isotope?style=for-the-badge&color=yellow)
  ![GitHub all releases](https://img.shields.io/github/downloads/isotope-mc/isotope/total?style=for-the-badge&color=red)
  
  ![Repo contributors](https://img.shields.io/github/contributors/isotope-mc/isotope?style=for-the-badge&color=brightgreen)
  [![Ask DeepWiki](https://deepwiki.com/badge.svg)](https://deepwiki.com/isotope-mc/isotope)
  
  [English](./README_EN.md) | **中文**
</div>

---

## �?核心特�?

- 🔧 **可配置的原版特�?* - 灵活调整游戏机制以适应不同服务器需�?
- 📊 **Tpsbar 支持** - 实时监控服务器性能状�?
- 🐛 **Folia Bug 修复** - 针对 Folia 已知问题的专项修�?
- 💾 **多存档格式支�?* - 支持 linear �?b_linear（linear 重新实现）存档格�?
- 🔌 **扩展 API 支持** - 为插件开发者提供更�?API 接口（持续开发中�?

## 📥 下载

### 稳定版本
所有发布版本都可以�?[Releases](https://github.com/isotope-mc/isotope/releases) 页面找到�?

### 开发版�?
如果您想体验最新功能，可以通过以下步骤自行构建�?

### 构建步骤

```bash
# 克隆项目
git clone https://github.com/isotope-mc/isotope.git
cd Isotope

# 应用补丁并构�?Paperclip JAR
chmod 755 ./scripts/setup_and_build.sh && ./scripts/setup_and_build.sh
```

构建完成后，您可以在 `isotope-server/build/libs` 目录中找到生成的 JAR 文件�?

## 🔌 API 使用

### Gradle 配置

```kotlin
repositories {
    maven {
        url = "https://repo.menthamc.org/repository/maven-public/"
    }
}

dependencies {
    compileOnly("me.earthme.isotope:isotope-api:$VERSION")
}
```

### Maven 配置

```xml
<repositories>
    <repository>
        <id>menthamc</id>
        <url>https://repo.menthamc.org/repository/maven-public/</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>me.earthme.isotope</groupId>
        <artifactId>isotope-api</artifactId>
        <version>$VERSION</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

## 💬 社区与支�?

> 如果您对这个项目感兴趣或有任何问题，请随时向我们提问�?

### 加入我们的社�?

- **QQ�?*: [1015048616](http://qm.qq.com/cgi-bin/qm/qr?_wv=1027&k=QML5kIVsniPi1PlZvnjHQT_02EHsZ5Jc&authKey=%2FTCJsZC7JFQ9sxAroPCKuYnlV57Z5fyqp36ewXZk3Sn4iJ9p4MB1JKdc%2FFcX3HOM&noverify=0&group_code=1015048616)
- **QQ频道**: [点击加入](https://pd.qq.com/s/eq9krf9j)
- **Telegram**: [点击加入](https://t.me/IsotopeMinecraft)
- **Discord**: [点击加入](https://discord.gg/Qd7m3V6eDx)

### 获取帮助

- 📋 [提交 Issue](https://github.com/isotope-mc/isotope/issues)
- 💬 [GitHub Discussions](https://github.com/isotope-mc/isotope/discussions)
- 📖 [项目文档](./docs/)

## 🐛 问题反馈

当您遇到任何问题时，请向我们提问，我们将尽力解决。请记得�?

- 📝 **清楚描述问题** - 详细说明问题的具体表�?
- 📋 **提供完整日志** - 包含错误日志和相关配置信�?
- 🔍 **环境信息** - 说明服务器版本、插件列表等环境详情
- 🔄 **复现步骤** - 如果可能，请提供问题复现的具体步�?

## 🤝 贡献代码

我们欢迎社区贡献！详细的贡献指南请查看：

- 📖 [贡献指南 (中文)](./docs/CONTRIBUTING.md)
- 📖 [Contributing Guide (English)](./docs/CONTRIBUTING_EN.md)

## 📊 项目统计

### BStats 数据

![bStats](https://bstats.org/signatures/server-implementation/Isotope.svg "bStats")

## 🎉 特别感谢

### 项目赞助�?

<div align="center">
  <b>感谢 <a href="https://github.com/LegacyLands">LegacyLands</a> 对本项目的赞�?/b>
  <br>
  <i>如果你想开发跨 Folia/�?Folia 平台的插件，<a href="https://github.com/LegacyLands/legacy-lands-library/">legacy-lands-library</a> 将会是个不错的选择</i>
  <br><br>
  <img src="public/image/legacy-lands-logo.png" alt="LegacyLands Logo" width="200">
</div>

---

<div align="center">
  <img src="public/image/rain-yun.png" alt="雨云" width="200">
  <br>
  <b>国际多线路选择，配套云存储</b>
  <br>
  购买服务后七天内不满意可以申请退订，强大的技术支持团队和高在线率客服
  <br>
  雨云云服务器，用稳定和性价比，助力您快速上�?
  <br>
  <a href="https://www.rainyun.com/aiyuyun_">点击前往雨云</a>
</div>

---

<div align="center">
  <img src="https://www.ej-technologies.com/images/product_banners/jprofiler_large.png" alt="Jprofiler Logo" width="200">
  <br>
  <i>如果你需要一个java profiler用于分析性能问题�?a href="https://www.ej-technologies.com/jprofiler">Jprofiler</a> 将会是个不错的选择</i>
  <br><br>
</div>

---

## �?请给我们一�?Star�?

> 你的每一个免费的 ⭐Star 就是我们每一个前进的动力�?

### Star 历史

<a href="https://star-history.com/#isotope-mc/isotope&IsotopeMC/Lophine&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=isotope-mc/isotope%2CIsotopeMC/Lophine&type=Date&theme=dark" />
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=isotope-mc/isotope%2CIsotopeMC/Lophine&type=Date" />
    <img alt="Star历史�? src="https://api.star-history.com/svg?repos=isotope-mc/isotope%2CIsotopeMC/Lophine&type=Date" />
  </picture>
</a>
<div align="center">
  <b>如果这个项目对您有帮助，请不要忘记给我们一�?⭐Star�?/b>
</div> 