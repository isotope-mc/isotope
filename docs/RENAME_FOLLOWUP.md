# Isotope → Isotope 重命名后续处理事项

> 本文档记录了项目从 **Isotope** 重命名为 **Isotope** 后，仍需手动处理的事项。
> 代码层面的重命名（Java 包、补丁文件、构建配置、文档、图片等）已全部完成。

## 📌 分支状态

| 分支 | 状态 |
|------|------|
| `ver/1.21.11` | ✅ 已重命名并推送（commit `89352826`） |
| `ver/1.20.2` | ❌ 未处理 |
| `ver/1.20.4` | ❌ 未处理 |
| `ver/1.21.4` | ❌ 未处理 |
| `ver/1.21.5` | ❌ 未处理 |
| `ver/1.21.6` | ❌ 未处理 |
| `ver/1.21.7` | ❌ 未处理 |
| `ver/1.21.8` | ❌ 未处理 |
| `ver/26.1.2` | ❌ 未处理 |
| `dev/1.20.6` | ❌ 未处理 |
| `dev/1.21` | ❌ 未处理 |
| `dev/1.21.1` | ❌ 未处理 |
| `dev/1.21.3` | ❌ 未处理 |
| `dev/1.21.4-hardfork` | ❌ 未处理 |
| `dev/1.21.4-hardfork-with-new-scheduler` | ❌ 未处理 |
| `dev/1.21.5` | ❌ 未处理 |
| `dev/26.2` | ❌ 未处理 |
| `dev/per-virtual-thread-tickregion` | ❌ 未处理 |
| `exp/neo-scheduler` | ❌ 未处理 |

> ⚠️ 每个分支对应不同的 Minecraft 版本，补丁文件集合各不相同，需逐个分支独立执行重命名操作。

---

## 🔴 阻塞项（不处理则无法构建）

### 1. 重新发布构建工具（最高优先级）

构建工具坐标已从 `moe.isotopemc` 改为 `moe.isotopemc`，但新坐标的构件尚未发布。

**需要重新发布以下构件：**

| 构件 | 旧坐标 | 新坐标 |
|------|--------|--------|
| 构建插件 (patcher) | `moe.isotopemc.hyacinthusweight.patcher` | `moe.isotopemc.hyacinthusweight.patcher` |
| 构建插件 (core) | `moe.isotopemc.hyacinthusweight.core` | `moe.isotopemc.hyacinthusweight.core` |
| 依赖 (clip) | `moe.isotopemc:hyacinthusclip` | `moe.isotopemc:hyacinthusclip` |

**当前版本（见 `gradle.properties`）：**
- `weightVersion=2.0.7`
- `clipVersion=3.0.15-SNAPSHOT`

**操作步骤：**
1. 获取 hyacinthusweight / hyacinthusclip 源码
2. 将其 `group` 从 `moe.isotopemc` 改为 `moe.isotopemc`
3. 重新构建并发布到 Maven 仓库（本地 `mavenLocal` 或远程仓库）
4. 确认 `settings.gradle.kts` 中的 `repositories` 能解析到新坐标

**验证：**
```bash
./gradlew build
```
如果插件解析失败，说明构建工具尚未以新坐标发布。

---

## 🟡 重要事项（影响项目完整性）

### 2. Git 远程仓库

当前 Git remote 仍指向旧的 Isotope 仓库：

```
archive  git@github.com:IsotopeCustomArchive/Isotope.git
folia    git@github.com:PaperMC/Folia.git
origin   git@github.com:isotope-mc/isotope.git
```

**需要处理：**
- [ ] 在 GitHub 上创建/重命名新仓库（如 `isotope-mc/isotope`）
- [ ] 更新 `origin` remote：
  ```bash
  git remote set-url origin git@github.com:isotope-mc/isotope.git
  ```
- [ ] 确认 `archive` remote（`IsotopeCustomArchive/Isotope`）是否仍需要，或更新为新地址
- [ ] `folia` remote 指向 PaperMC/Folia，无需改动

### 3. GitHub 仓库重命名

- [ ] 将 GitHub 仓库 `isotope-mc/isotope` 重命名为 `isotope-mc/isotope`
- [ ] 更新仓库描述、Topics、README 中的链接
- [ ] 如有 Fork 网络，通知 Fork 者更新 remote

### 4. CI 工作流验证

`.github/workflows/build.yml` 已更新为 "Isotope CI"，但需要验证：

- [ ] 确认 CI 中引用的产物路径 `isotope-server/build/libs/*-paperclip*.jar` 与实际构建输出一致
- [ ] 确认 CI 中使用的构建工具版本（`weightVersion`）已发布新坐标
- [ ] 确认 CI 的 `mavenLocal` 或远程仓库配置能解析 `moe.isotopemc.*`
- [ ] 触发一次 CI 构建验证全流程

### 5. 本地 Maven 仓库

`maven-repo/` 目录当前为空。如果构建工具发布到本地仓库：

- [ ] 将新坐标的构建工具构件放入 `maven-repo/` 或 `~/.m2/repository/`
- [ ] 确认 `settings.gradle.kts` 中 `mavenLocal()` 能正确解析

---

## 🟢 建议事项（提升完整性）

### 6. 构建验证

完成上述阻塞项后，执行完整构建验证：

```bash
# 清理旧构建产物
./gradlew clean

# 完整构建
./gradlew build

# 验证产物名称
ls isotope-server/build/libs/
# 期望看到: isotope-server-1.21.11-R0.1-SNAPSHOT-*.jar
```

**检查清单：**
- [ ] 构建成功无错误
- [ ] 产物 jar 名称包含 `isotope` 而非 `isotope`
- [ ] jar manifest 中 `Implementation-Title` = `Isotope`
- [ ] jar manifest 中 `Brand-Id` = `isotopemc:isotope`
- [ ] 服务器启动后品牌标识正确显示

### 7. 旧构建产物清理

`build/` 和 `.gradle/` 目录中仍有旧的 Isotope 构建产物（缓存）：

```bash
# 清理所有构建缓存
./gradlew clean
rm -rf .gradle/
rm -rf build/ isotope-api/build/ isotope-server/build/
```

### 8. 外部链接与引用

- [ ] 检查项目网站（如有）中的图片引用是否已更新为 `Isotope_*.png`
- [ ] 检查 `public/image/` 下的图片是否被其他外部资源引用
- [ ] 检查 `FUNDING.yml` 中的赞助链接是否仍有效
- [ ] 检查 `LICENSE.md` 中的版权信息是否需要更新

### 9. 文档一致性

- [ ] 确认 `README.md` / `README_EN.md` 中所有链接、截图引用正确
- [ ] 确认 `docs/CONTRIBUTING.md` / `docs/CONTRIBUTING_EN.md` 中的构建说明与新坐标一致
- [ ] 确认 `LICENSE.md` 中的项目名称已更新

---

## 📋 重命名范围回顾

| 类别 | 状态 | 说明 |
|------|------|------|
| Java 包目录 | ✅ 完成 | `me.earthme.isotope` → `me.earthme.isotope` |
| Java 类文件名 | ✅ 完成 | `IsotopeConfig.java` 等 → `Isotope*.java` |
| Java 文件内容 | ✅ 完成 | 187 个文件 |
| 补丁文件内容 | ✅ 完成 | 85 个补丁，202 处包引用 |
| 补丁文件名 | ✅ 完成 | 4 个文件 |
| 构建配置 | ✅ 完成 | `settings.gradle.kts`、`build.gradle.kts`、`build.gradle.kts.patch` |
| CI 工作流 | ✅ 完成 | `build.yml` |
| 文档 | ✅ 完成 | README、CONTRIBUTING、LICENSE |
| 图片文件 | ✅ 完成 | 12 个文件（png + svg） |
| 脚本 | ✅ 完成 | `scripts/` 下所有脚本 |
| 构建工具发布 | ❌ 待处理 | 需以 `moe.isotopemc` 坐标重新发布 |
| Git 仓库 | ❌ 待处理 | 需重命名/更新 remote |
| 构建验证 | ❌ 待处理 | 需执行完整构建确认 |

---

*文档生成时间：2026-12-05*
*重命名执行者：CodeAI*
