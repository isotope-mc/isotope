<div align="center">
  <img src="./public/image/Isotope_5.png" alt="isotope Logo" width="300">
  
  # isotope
  
  *Designed for survival and anarchy servers, providing optimizations, configurable vanilla features, and rich API support*
  
  ![Created At](https://img.shields.io/github/created-at/isotope-mc/isotope?style=for-the-badge&color=blue)
  [![License](https://img.shields.io/github/license/isotope-mc/isotope?style=for-the-badge&color=green)](LICENSE.md)
  [![Issues](https://img.shields.io/github/issues/isotope-mc/isotope?style=for-the-badge&color=orange)](https://github.com/isotope-mc/isotope/issues)
  
  ![Commit Activity](https://img.shields.io/github/commit-activity/w/isotope-mc/isotope?style=for-the-badge&color=purple)
  ![CodeFactor Grade](https://img.shields.io/codefactor/grade/github/isotope-mc/isotope?style=for-the-badge&color=yellow)
  ![GitHub all releases](https://img.shields.io/github/downloads/isotope-mc/isotope/total?style=for-the-badge&color=red)
  
  ![Repo contributors](https://img.shields.io/github/contributors/isotope-mc/isotope?style=for-the-badge&color=brightgreen)
  [![Ask DeepWiki](https://deepwiki.com/badge.svg)](https://deepwiki.com/isotope-mc/isotope)
  
  **English** | [中文](./README.md)
</div>

---

## ✨ Core Features

- 🔧 **Configurable Vanilla Features** - Flexibly adjust game mechanics to suit different server needs
- 📊 **Tpsbar Support** - Real-time server performance monitoring
- 🐛 **Folia Bug Fixes** - Targeted fixes for known Folia issues
- 💾 **Multiple World Format Support** - Support for linear and b_linear (linear reimplementation) world formats
- 🔌 **Extended API Support** - More API interfaces for plugin developers (ongoing development)
- ⚡ **Performance Optimizations** - Optimized specifically for high-load survival and anarchy servers

## 📥 Download

### Stable Releases
All release versions can be found on the [Releases](https://github.com/isotope-mc/isotope/releases) page.

### Development Builds
If you want to experience the latest features, you can build it yourself following the steps below.

### Build Steps

```bash
# Clone the project
git clone https://github.com/isotope-mc/isotope.git
cd isotope

# Apply patches and build Paperclip JAR
chmod 755 ./scripts/setup_and_build.sh && ./scripts/setup_and_build.sh
```

After building, you can find the generated JAR file in the `build/libs` directory.

## 🔌 API Usage

### Gradle Configuration

```kotlin
repositories {
    maven {
        url = "https://repo.bacteriawa.com/repository/maven-public/"
    }
}

dependencies {
    compileOnly("me.earthme.isotope:isotope-api:26.1.2.build.+")
}
```

### Maven Configuration

```xml
<repositories>
    <repository>
        <id>repository</id>
        <url>https://repo.bacteriawa.com/repository/maven-public/</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>me.earthme.isotope</groupId>
        <artifactId>isotope-api</artifactId>
        <version>[26.1.2.build,)</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

## 💬 Community & Support

> If you're interested in this project or have any questions, feel free to ask us.

### Join Our Community

- **QQ Group**: [1015048616](http://qm.qq.com/cgi-bin/qm/qr?_wv=1027&k=QML5kIVsniPi1PlZvnjHQT_02EHsZ5Jc&authKey=%2FTCJsZC7JFQ9sxAroPCKuYnlV57Z5fyqp36ewXZk3Sn4iJ9p4MB1JKdc%2FFcX3HOM&noverify=0&group_code=1015048616)
- **QQ Channel**: [Join Here](https://pd.qq.com/s/eq9krf9j)
- **Telegram**: [Join Here](https://t.me/isotopeMinecraft)
- **Discord**: [Join Here](https://discord.gg/Qd7m3V6eDx)

### Get Help

- 📋 [Submit Issues](https://github.com/isotope-mc/isotope/issues)
- 💬 [GitHub Discussions](https://github.com/isotope-mc/isotope/discussions)
- 📖 [Project Documentation](./docs/)

## 🐛 Bug Reports

When you encounter any issues, please ask us and we'll do our best to resolve them. Please remember to:

- 📝 **Describe the problem clearly** - Provide detailed information about the specific issue
- 📋 **Provide complete logs** - Include error logs and relevant configuration information
- 🔍 **Environment details** - Specify server version, plugin list, and other environment details
- 🔄 **Reproduction steps** - If possible, provide specific steps to reproduce the issue

## 🤝 Contributing

We welcome community contributions! For detailed contribution guidelines, please see:

- 📖 [Contributing Guide (English)](./docs/CONTRIBUTING_EN.md)
- 📖 [贡献指南 (中文)](./docs/CONTRIBUTING.md)

## 📊 Project Statistics
