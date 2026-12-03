# DevCodex — 程序员编程手册与交互实验室

<p align="center">
  <strong>18 门编程语言与工程手册 · 交互式算法动画 · 多语 Rosetta 对比 · 正则实时沙盒 · 编程闯关与个人代码库</strong>
</p>

<p align="center">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white" />
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" />
  <img alt="Min SDK" src="https://img.shields.io/badge/Min%20SDK-26%20(Android%208.0)-34D399" />
  <img alt="Target SDK" src="https://img.shields.io/badge/Target%20SDK-35-38BDF8" />
  <img alt="Offline First" src="https://img.shields.io/badge/Offline-100%25%20Local-FBBF24" />
</p>

---

## 核心亮点

- **18 门语言与工程全栈手册（63 个精选专题）**：
  - **系统与后端**：Rust、Go、C++20、C、Java 21、C# 12
  - **移动与前端**：Kotlin、TypeScript、JavaScript ES2024、Swift 6、Dart 3
  - **脚本与数据**：Python 3.12、SQL (PostgreSQL / SQLite)、Bash & Linux CLI
  - **工程与算法**：Git 救援与变基、Docker 多阶段构建、设计模式、核心算法模板
- **自研 IDE 级语法高亮组件 (`SyntaxCodeBlock`)**：支持关键词、类型、字符串、注释、数字、注解着色，行号对齐、横向滚动、一键复制（带触感反馈）及可调代码字号（`11sp / 13sp / 15sp`）。
- **Dev Lab 五合一交互实验室**：
  1. **算法步进动画**：冒泡、选择、插入、快速、归并排序与二分查找，Canvas 动态柱状图 + 同步伪代码行高亮 + 播放/暂停/单步回退/倍速控制。
  2. **多语 Rosetta 对比**：任意挑选 2 门主流语言（Kotlin / Rust / Go / Python / TypeScript / Java / C++ / Swift / Dart / C#），同屏对比变量、空安全与错误处理、集合变换、异步并发与数据模型。
  3. **正则实时沙盒**：实时高亮匹配区段、提取捕获分组 `$0..$n`、支持 `IgnoreCase` / `Multiline` 开关与 Email / SemVer / IPv4 / ISO 日期 / Hex / JWT 预设模板。
  4. **Big-O 曲线 & 16-Bit 位运算 / Chmod 计算器**：滑动 `N` 动态绘制复杂度增长曲线，支持点击切换 16 位二进制位、`HEX/DEC/OCT` 转换、`& | ^ << >>` 运算及 Linux `rwxr-xr-x` (`0755`) 权限可视化计算。
  5. **HTTP 状态码排查 & 数据结构复杂度速查表**。
- **Coding Arena 编程闯关与 3D 闪卡**：
  - 支持分赛道刷题、代码输出预测、连击加成 XP、实时解析面板与开发者段位成长体系（`Hello World 新秀` → `Kernel Legend 内核传奇`）。
  - 3D 翻转闪卡模式，随时碎片化记忆语言陷阱与底层原理。
- **Dev Vault 个人仓库**：掌握进度柱状图、专题书签收藏、自定义代码片段库（增删复制持久化），支持深色/浅色/跟随系统主题切换。

---

## 应用截图

| 手册首页 (`Codex`) | 语言专题与语法高亮 | 算法步进动画 (`Dev Lab`) | 多语对比 (`Rosetta`) |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01_codex_home.png" width="210" /> | <img src="docs/screenshots/02_language_detail.png" width="210" /> | <img src="docs/screenshots/03_lab_algo_viz.png" width="210" /> | <img src="docs/screenshots/04_lab_rosetta.png" width="210" /> |

| 正则沙盒实时高亮 | Big-O 曲线与位运算 | 编程闯关 (`Arena`) | 仓库与进度统计 (`Vault`) |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/05_lab_regex.png" width="210" /> | <img src="docs/screenshots/06_lab_bits_bigo.png" width="210" /> | <img src="docs/screenshots/07_arena_quiz.png" width="210" /> | <img src="docs/screenshots/08_vault_profile.png" width="210" /> |

---

## 技术架构与目录结构

项目遵循 Clean Architecture 与单向数据流（UDF / MVVM）：

```text
app/src/main/
├── assets/handbook/               # 内置离线 JSON 知识库（语言手册 / Rosetta / 题库 / 实验室预设）
└── java/com/devcodex/app/
    ├── MainApplication.kt         # 持有单例 AppContainer
    ├── MainActivity.kt            # Edge-to-Edge 宿主 + 主题 / 代码字号 / 触感注入
    ├── core/
    │   ├── common/                # AppResult、DispatcherProvider、appViewModelFactory
    │   └── di/AppContainer.kt     # 手动依赖注入容器
    ├── domain/
    │   ├── model/                 # 手册、Rosetta、题库、用户进度、段位模型
    │   ├── repository/            # HandbookRepository / UserProgressRepository / PreferencesRepository
    │   ├── syntax/                # SyntaxTokenizer（多语言词法高亮引擎）
    │   └── lab/                   # AlgorithmEngine / RegexTesterEngine / BitwiseCalculator
    ├── data/
    │   ├── handbook/              # AssetHandbookRepository（协程 + Mutex 缓存）
    │   └── preferences/           # Jetpack DataStore + kotlinx.serialization 持久化
    └── ui/
        ├── components/            # SyntaxCodeBlock、LanguageBadge、AppBottomBar、状态占位组件
        ├── navigation/            # AppRoute、TopLevelDestination、AppNavHost
        ├── screens/
        │   ├── codex/             # 手册目录、模糊搜索与今日秘籍
        │   ├── detail/            # 语言专题详情、收藏与掌握追踪
        │   ├── lab/               # 5 合 1 交互实验室
        │   ├── arena/             # 编程闯关与 3D 闪卡
        │   ├── vault/             # 进度档案、收藏与个人代码片段库
        │   └── settings/          # 主题、代码字号、触感与重置控制
        └── theme/                 # Tokyo Night 风格色板、字号与 Material 3 主题
```

---

## 构建、测试与运行

### 环境要求

- **JDK**: Java 17
- **Android SDK**: `compileSdk = 35`, `minSdk = 26`, `targetSdk = 35`
- **Gradle**: `8.11.1`（已内置 `./gradlew`）

### 本地配置

在项目根目录创建或确认 `local.properties` 指向本地 Android SDK：

```properties
sdk.dir=/path/to/Android/sdk
```

### 运行单元测试与构建 APK

```bash
# 运行全部 JVM 单元测试（核心引擎、资产完整性与 ViewModel 状态测试）
./gradlew testDebugUnitTest

# 构建 Debug APK
./gradlew assembleDebug

# 安装到已连接的真机或模拟器
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### 发布构建

```bash
./gradlew assembleRelease
```

---

## 单元测试覆盖

测试套件位于 `app/src/test/java/com/devcodex/app/`：

- `AssetHandbookRepositoryTest`：验证全部 4 份内置 JSON 资产完整性、ID 唯一性、测验索引合法性、正则预设有效性以及异常传播。
- `SyntaxTokenizerTest`：验证关键字、类型、多种注释格式（`//`, `#`, `--`, `/* */`）、转义字符串与数字词法切分。
- `LabEnginesTest`：验证 5 种排序算法终态正确性、二分查找命中与缺失边界、正则容错及 16-bit 位运算 / `chmod` 权限转换。
- `FeatureViewModelsTest` & `LabAndDetailViewModelsTest` & `SettingsViewModelTest`：验证 Codex、Detail、Lab、Arena、Vault、Settings 全部交互状态流与错误边界。
