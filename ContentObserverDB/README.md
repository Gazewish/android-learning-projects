# Android 实验项目路径与数据库说明文档

本文档整理了在 `E:\AndroidStudio\Project` 下新建的两个 Android Studio 项目（**ContentObserverDB + MonitorData** 与 **CountDuck 数鸭子**）的全部本地路径、SQLite 数据库在设备内的存储路径、表结构、APK 产物路径以及运行调试方法。

---

## 一、项目根目录总览

| 序号 | 项目名称 | 本地根目录路径 | 包含模块 / 包名 | 核心知识点 |
| --- | --- | --- | --- | --- |
| 1 | **ContentObserverDB** | `E:\AndroidStudio\Project\ContentObserverDB` | `:app`（`cn.itcast.contentobserverdb`）<br>`:monitordata`（`cn.itcast.monitordata`） | SQLite + `ContentProvider` + 跨应用 `ContentObserver` |
| 2 | **CountDuck（数鸭子）** | `E:\AndroidStudio\Project\CountDuck` | `:app`（`cn.itcast.countduck`） | 有序广播 `sendOrderedBroadcast` + 优先级 `BroadcastReceiver` |

- **Android SDK 路径**：`E:\AndroidStudio\SDK`
- **Gradle / AGP 版本**：Gradle `9.5.0` / AGP `9.3.0` / `compileSdk 37` / `minSdk 24` / `targetSdk 35` / Java `11`
- **验证截图目录**：`D:\Antigravity\android-verify`

---

## 二、SQLite 数据库存储位置与结构说明

### 1. 设备（模拟器 / 真机）内数据库物理路径

数据库由 `PersonDBOpenHelper` 在 `cn.itcast.contentobserverdb` 应用首次读写时自动创建，位于 Android 应用私有目录：

- **主数据库文件**：`/data/data/cn.itcast.contentobserverdb/databases/person.db`
- **SQLite 日志/WAL 伴随文件**：
  - `/data/data/cn.itcast.contentobserverdb/databases/person.db-journal`（或 `-wal` / `-shm`）

> 说明：Windows 磁盘上的项目源码目录里**不会**直接存放 `.db` 文件；`.db` 文件是在 App 运行于 Android 模拟器（`Medium_Phone`）或真机内部后，动态生成在设备存储空间的 `/data/data/<包名>/databases/` 目录中。

### 2. 数据表结构（`person.db`）

- **数据库名**：`person.db`（版本：`1`）
- **表名**：`info`

| 字段名 | 类型 | 约束 | 说明 |
| --- | --- | --- | --- |
| `_id` | `INTEGER` | `PRIMARY KEY AUTOINCREMENT` | 主键自增 ID |
| `name` | `VARCHAR(20)` | - | 名称（添加时写入 `itcast_1` 等，更新时改为 `updated_itcast`） |
| `number` | `VARCHAR(20)` | - | 编号/号码（添加时写入 `10001` 等，更新时改为 `888888`） |

### 3. ContentProvider 访问 URI

- **Authority**：`cn.itcast.contentobserverdb.personprovider`
- **整表 URI**：`content://cn.itcast.contentobserverdb.personprovider/info`
- **单行 URI**：`content://cn.itcast.contentobserverdb.personprovider/info/#`
- **跨应用可见性**：`MonitorData` 的 `AndroidManifest.xml` 中已配置 `<queries>` 声明，兼容 Android 11+（API 30–37）。

### 4. 如何直接查看数据库内容

1. **方式一：App 界面实时查看**
   - 打开 `ContentObserverDB`，底部「数据表实时快照（info）」卡片会实时列出全部记录。
2. **方式二：Android Studio 图形化查看（推荐）**
   - 运行 `ContentObserverDB` 后，打开底部面板 **App Inspection → Database Inspector**，即可直接查看/编辑 `person.db` → `info` 表。
   - 或打开右侧 **Device Explorer**，展开路径 `/data/data/cn.itcast.contentobserverdb/databases/person.db` 导出文件。
3. **方式三：ADB 命令行导出或查询**
   ```powershell
   # 通过 ContentProvider 直接查询当前全部数据
   & 'E:\AndroidStudio\SDK\platform-tools\adb.exe' shell content query --uri content://cn.itcast.contentobserverdb.personprovider/info

   # 查看设备内数据库文件（需 debuggable 应用 run-as 权限）
   & 'E:\AndroidStudio\SDK\platform-tools\adb.exe' shell "run-as cn.itcast.contentobserverdb ls -la databases/"

   # 将数据库导出到 D:\Antigravity\person.db
   & 'E:\AndroidStudio\SDK\platform-tools\adb.exe' exec-out "run-as cn.itcast.contentobserverdb cat databases/person.db" > D:\Antigravity\person.db
   ```

---

## 三、项目一详细文件清单：`ContentObserverDB`

项目根目录：`E:\AndroidStudio\Project\ContentObserverDB`

### 1. Gradle 配置文件
- `E:\AndroidStudio\Project\ContentObserverDB\settings.gradle.kts`（包含 `:app` 与 `:monitordata`）
- `E:\AndroidStudio\Project\ContentObserverDB\build.gradle.kts`
- `E:\AndroidStudio\Project\ContentObserverDB\local.properties`
- `E:\AndroidStudio\Project\ContentObserverDB\gradle\libs.versions.toml`

### 2. 模块一：`:app`（数据库提供者应用 · `cn.itcast.contentobserverdb`）
- **模块配置**：`E:\AndroidStudio\Project\ContentObserverDB\app\build.gradle.kts`
- **清单文件**：`E:\AndroidStudio\Project\ContentObserverDB\app\src\main\AndroidManifest.xml`（注册 `PersonProvider` 且 `exported="true"`）
- **Java 源码**：
  - `E:\AndroidStudio\Project\ContentObserverDB\app\src\main\java\cn\itcast\contentobserverdb\PersonDBOpenHelper.java`（SQLite 建表）
  - `E:\AndroidStudio\Project\ContentObserverDB\app\src\main\java\cn\itcast\contentobserverdb\PersonProvider.java`（ContentProvider 增删改查与 `notifyChange`）
  - `E:\AndroidStudio\Project\ContentObserverDB\app\src\main\java\cn\itcast\contentobserverdb\MainActivity.java`（UI 控制、日志输出与实时表快照）
- **界面布局**：
  - `E:\AndroidStudio\Project\ContentObserverDB\app\src\main\res\layout\activity_main.xml`
  - `E:\AndroidStudio\Project\ContentObserverDB\app\src\main\res\layout\item_db_row.xml`
- **插画与图标资源**：
  - `E:\AndroidStudio\Project\ContentObserverDB\app\src\main\res\drawable-nodpi\img_detective_hero.jpg`
  - `E:\AndroidStudio\Project\ContentObserverDB\app\src\main\res\drawable\`（操作卡片样式与矢量图标）
- **编译输出 APK**：
  - `E:\AndroidStudio\Project\ContentObserverDB\app\build\outputs\apk\debug\app-debug.apk`

### 3. 模块二：`:monitordata`（数据监测应用 · `cn.itcast.monitordata`）
- **模块配置**：`E:\AndroidStudio\Project\ContentObserverDB\monitordata\build.gradle.kts`
- **清单文件**：`E:\AndroidStudio\Project\ContentObserverDB\monitordata\src\main\AndroidManifest.xml`（含 `<queries>`）
- **Java 源码**：
  - `E:\AndroidStudio\Project\ContentObserverDB\monitordata\src\main\java\cn\itcast\monitordata\MainActivity.java`（注册 `ContentObserver`，监听变动并打印日志）
- **界面布局**：
  - `E:\AndroidStudio\Project\ContentObserverDB\monitordata\src\main\res\layout\activity_main.xml`
  - `E:\AndroidStudio\Project\ContentObserverDB\monitordata\src\main\res\layout\item_event_card.xml`
- **编译输出 APK**：
  - `E:\AndroidStudio\Project\ContentObserverDB\monitordata\build\outputs\apk\debug\monitordata-debug.apk`

---

## 四、项目二详细文件清单：`CountDuck`（数鸭子）

项目根目录：`E:\AndroidStudio\Project\CountDuck`

- **Gradle 配置**：
  - `E:\AndroidStudio\Project\CountDuck\settings.gradle.kts`
  - `E:\AndroidStudio\Project\CountDuck\app\build.gradle.kts`
- **清单文件**：
  - `E:\AndroidStudio\Project\CountDuck\app\src\main\AndroidManifest.xml`
- **Java 源码**：
  - `E:\AndroidStudio\Project\CountDuck\app\src\main\java\cn\itcast\countduck\MainActivity.java`（发送有序广播、注册/反注册接收器、界面动效）
  - `E:\AndroidStudio\Project\CountDuck\app\src\main\java\cn\itcast\countduck\DuckOneReceiver.java`（优先级 `1000`，报数 `1`）
  - `E:\AndroidStudio\Project\CountDuck\app\src\main\java\cn\itcast\countduck\DuckTwoReceiver.java`（优先级 `800`，报数 `2`）
  - `E:\AndroidStudio\Project\CountDuck\app\src\main\java\cn\itcast\countduck\DuckThreeReceiver.java`（优先级 `600`，报数 `3`）
  - `E:\AndroidStudio\Project\CountDuck\app\src\main\java\cn\itcast\countduck\OnDuckCountListener.java`（报数回调接口）
- **界面布局**：
  - `E:\AndroidStudio\Project\CountDuck\app\src\main\res\layout\activity_main.xml`
- **绘本插画资源**：
  - `E:\AndroidStudio\Project\CountDuck\app\src\main\res\drawable-nodpi\bg_pond_scene.jpg`（池塘背景）
  - `E:\AndroidStudio\Project\CountDuck\app\src\main\res\drawable-nodpi\img_boy_megaphone.png`（小男孩喇叭透明素材）
  - `E:\AndroidStudio\Project\CountDuck\app\src\main\res\drawable-nodpi\img_duck.png`（小黄鸭透明素材）
- **编译输出 APK**：
  - `E:\AndroidStudio\Project\CountDuck\app\build\outputs\apk\debug\app-debug.apk`

---

## 五、Logcat 过滤标签与验证要点

| 应用 | 包名 | Logcat 过滤 Tag | 预期日志内容 |
| --- | --- | --- | --- |
| `ContentObserverDB` | `cn.itcast.contentobserverdb` | `数据库应用` | `添加` / `更新` / `删除` / `查询 -> ...` |
| `MonitorData` | `cn.itcast.monitordata` | `监测数据变化` | `有人动了你的数据库!`（后台监听在 Android 10+ 会有约 10 秒系统节流延迟） |
| `CountDuck`（数鸭子） | `cn.itcast.countduck` | `数鸭子` | `点击喇叭发送有序广播：开始数鸭子！`<br>`监听器1号收到广播，报数：1`<br>`监听器2号收到广播，报数：2`<br>`监听器3号收到广播，报数：3` |

---

## 六、验证截图存放位置

所有实机运行截图统一保存在 `D:\Antigravity\android-verify\` 目录下：
- `D:\Antigravity\android-verify\v3_contentobserverdb.png`
- `D:\Antigravity\android-verify\v3_monitordata.png`
- `D:\Antigravity\android-verify\v3_countduck.png`
