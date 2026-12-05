# Luminol → Isotope 分支重命名操作指南

> 本文档是给其他开发助手/维护者使用的交接指令。
> 目标：把仓库中仍使用 **Luminol** 命名的版本分支，逐个迁移到 **Isotope** 命名。
> 本仓库是**纯补丁仓库**，遵循本文档的操作顺序可避免误提交生成源码。

## 🔍 项目背景（必须理解）

- 这是兼容 Paper/Folia 生态的 Minecraft 服务器内核 fork 项目。
- 仓库结构为**纯补丁仓库**：业务代码不以 `.java` 源码形式进库，而是以 `.patch` 补丁文件保存在：
  - `isotope-server/minecraft-patches/`
  - `isotope-server/paper-patches/`
  - `isotope-api/paper-patches/`
- `.java` 源码由构建工具（paperweight 家族插件 `hyacinthusweight`）在 `applyAllPatches` 时生成，这些生成目录**绝对不允许提交**。

## ✅ 参考蓝本

`ver/1.21.11` 分支已完成完整重命名，以它为样板对照操作。

| 提交 | 用途 |
|------|------|
| `89352826` Rebrand Luminol to Isotope | 改名主体 |
| `6fcad0f6` fix: remove build-generated source files | 修正：移除误提交的构建生成源码 |
| `7dd34f6b` fix: remove all Java source files | 修正：移除误提交的项目 java 源码 |
| `b130e6a3` chore: ignore java source residue | 补充 `.gitignore` 规则 |

用 `git show <提交> --stat` 查看各提交改动过的文件清单，逐项对照迁移。

## 🛠 执行清单

1. **目录重命名**：`luminol-api` → `isotope-api`、`luminol-server` → `isotope-server`
   - 使用 `git mv` 保留历史。
2. **构建脚本与元数据**：
   - `settings.gradle.kts`：`rootProject.name`、`include(...)`
   - `build.gradle.kts` / `gradle.properties`：`group`、module 引用
   - 各 `.patch` 内对构建文件的路径引用
3. **文档与 CI**：`README.md`、`README_EN.md`、`docs/`、`.github/workflows` 中的仓库名、徽章 URL、插件 id。
4. **Java 包名迁移**（如 `me.earthme.luminol` → `me.earthme.isotope`）：修改必须**回写进对应 `.patch` 内容**，而不是提交源码。
5. **更新 `.gitignore`**：目录改名后所有旧 `luminol-*` 路径规则全部失效，必须补充 `isotope-*` 规则，至少覆盖：
   ```
   isotope-server/src/main/java/
   isotope-api/src/main/java/
   isotope-server/src/test/
   isotope-api/src/test/
   isotope-server/src/main/resources/
   isotope-server/src/log4jPlugins/
   isotope-server/src/assembly/
   isotope-api/src/main/javadoc/
   isotope-server/minecraft-patches/todo/*.java
   ```

## ⛔ 禁止事项

- 禁止把 `isotope-server/src`、`isotope-api/src` 下的任何 `.java` 文件加入提交（它们是 `applyAllPatches` 生成的构建产物）。
- 禁止提交 `build/` 目录、Gradle 缓存。
- 提交前必须执行 `git status` 自查；若待提交列表中出现 `.java`，说明 `.gitignore` 未覆盖干净，先补规则再提交，**不要继续 `git add`**。

## ✔ 验收标准

```bash
# 1. 必须返回 0 条
git ls-files '*.java'

# 2. 业务代码应当只有补丁和构建脚本
git ls-files | Select-String '\.java$'

# 3. 旧 "luminol" 字样（元数据层面）清除干净
git grep -i luminol -- '.github' '*.kts' '*.properties' '*.md'
```

- [ ] `git ls-files '*.java'` 返回 0 条
- [ ] 所有旧 `luminol` 字样（构建脚本、CI、文档层）清除干净
- [ ] 分支可通过 `./gradlew applyAllPatches` + `createMojmapPaperclipJar` 完整构建

## 🗂 分支状态清单

建议在每个分支维护一张重命名进度登记表（参考 `ver/1.21.11` 分支已建立的处理方式），
记录各版本分支的迁移状态：✅ 已完成 / ❌ 未处理，逐行更新。

| 字段 | 说明 |
|------|------|
| 分支名 | 如 `ver/1.21.4`、`dev/26.2` |
| MC 版本 | 该分支对应的 Minecraft 版本 |
| 状态 | ✅ 已重命名 / ❌ 未处理 |

> ⚠️ 每个分支对应不同的 Minecraft 版本，补丁文件集合各不相同，需逐个分支独立执行重命名操作。