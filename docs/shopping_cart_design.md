# 《移动应用程序开发》作业三 设计文档

## 1. 目标与背景（Intent & Why）

为《移动应用程序开发》作业三开发两款界面美观、交互完整的 Android 原生应用程序（Java），在本地 Android 模拟器（`Medium_Phone`）上运行并通过功能与界面验证；待用户确认 UI 界面效果后，再进入实验报告整理阶段。

### 核心目标（Goals）
1. **程序 1（`ShoppingCart` 购物车）**：实现以列表形式展示购物车商品（商品名称、单价、数量、小计），支持完整的**增、删、改、查**操作并持久化存储在本地 SQLite 数据库中，同时具备现代电商购物车级的视觉层次与交互体验。
2. **程序 2（`ModularContacts` 模块化联系人数据库）**：采用自建模块化多表 SQLite 数据库与自定义 `ContentProvider`，将联系人资料拆分为多个独立数据表并通过 `contact_id` 关联；支持**多个自定义 `Uri`** 分别读取主表、电话表、扩展表及跨表联合后的联系人姓名与电话，并将查询结果与当前 `Uri` 直观呈现在界面中。
3. **高颜值 UI 与实机可验证性**：卡片化排版、清晰色彩语义、圆角徽章、空状态/反馈提示完善；两款 App 均可一键通过 Gradle 编译为 Debug APK 并部署到 `Medium_Phone` 模拟器截图展示。

### 非目标与反目标（Non-Goals & Anti-Goals）
- **暂不生成实验报告**：本阶段仅完成代码开发、APK 构建、模拟器运行与 UI 截图确认，不生成 `.docx` 报告。
- **反目标**：禁止出现简陋的原生无样式 `ListView`/默认紫按钮堆砌；禁止硬编码假数据绕过 SQLite/`ContentProvider` 查询；禁止未在模拟器真实运行即宣称 UI 完成。

---

## 2. 技术约束（Constraints）

- **存储路径**：
  - Android Studio 工程目录（遵循用户指定路径）：
    - 程序 1：`E:\AndroidStudio\Project\ShoppingCart`
    - 程序 2：`E:\AndroidStudio\Project\ModularContacts`
  - 设计文档、UI 验证截图与后续实验报告：`D:\Antigravity\移动开发作业3\`（截图存放在 `D:\Antigravity\移动开发作业3\screenshots\`）
- **构建与 SDK 环境**（与本地既有项目 `E:\AndroidStudio\Project\ContentObserverDB` 保持一致，直接复用本地 Gradle/Maven 缓存）：
  - Android SDK：`E:\AndroidStudio\SDK`
  - Gradle：`9.5.0` / AGP：`9.3.0`
  - `compileSdk`：`37` / `minSdk`：`24` / `targetSdk`：`35`
  - Java 版本：`11`
  - 依赖库：`androidx.appcompat:appcompat:1.6.1`、`com.google.android.material:material:1.10.0`、`androidx.constraintlayout:constraintlayout:2.1.4`、`androidx.recyclerview:recyclerview:1.3.2`（若本地缓存已含 `recyclerview`，否则使用 `material` 自带或标准 `RecyclerView` 依赖）。
- **验证设备**：Android Emulator AVD `Medium_Phone`。

---

## 3. 技术方案对比与选型（Approaches）

针对**程序 2（模块化联系人数据库）**，此前评估了两种方案：
- **方案 A（已选定）：自建模块化多表 SQLite + 自定义 `ContentProvider`**
  - 自行设计 `contacts`、`phones`、`contact_profiles` 三张关联表，由 `contact_id` 外键关联，并注册自定义 `ContactsProvider` 暴露多套 `Uri`。
  - **优点**：完全契合题目“自己设定 Uri 与分表关联”，预置真实示例数据后开箱即用，且能在 UI 中清晰展示多表模块化结构与不同 `Uri` 的返回差异。
- **方案 B（未选用）：读取系统通讯录 `ContactsContract`**
  - 直接读取系统自带的 `ContactsContract` 表。
  - **舍弃原因**：模拟器默认通讯录为空，无法直观体现“自己设定多表结构与 Uri”，演示与可控性不如自建方案。

针对**程序 1（购物车列表）**，选用 `SQLiteOpenHelper` + `CartDao` + `RecyclerView`（`MaterialCardView` 条目）+ `BottomSheetDialog` / Material 弹窗表单实现增删改查，相比老式 `ListView` + `SimpleAdapter` 具有更好的圆角卡片排版、局部刷新动画与现代交互体验。

---

## 4. 程序 1 详细设计：`ShoppingCart`（精品生鲜/数码购物车）

- **包名**：`cn.itcast.shoppingcart`
- **视觉风格**：暖琥珀橙与深墨灰配色（背景 `#F7F8FA`，主强调色 `#FF6B35` 珊瑚橙，卡片纯白 `#FFFFFF` 配 `18dp` 圆角与轻描边 `#EAECEF`，价格与总额采用等宽数字对齐感字体）。
- **数据层（SQLite）**：
  - 数据库名：`shopping_cart.db`（版本 `1`）
  - 表 `cart_items`：
    - `_id` (`INTEGER PRIMARY KEY AUTOINCREMENT`)
    - `name` (`TEXT NOT NULL`) — 商品名称
    - `category` (`TEXT`) — 分类标签（如“数码外设”“精品果蔬”“日用好物”，用于卡片小徽章与图标配色）
    - `price` (`REAL NOT NULL`) — 单价（元）
    - `quantity` (`INTEGER NOT NULL`) — 数量
    - `updated_at` (`INTEGER`) — 更新时间戳
  - 首次创建数据库时预置 4–5 条典型商品（如机械键盘、降噪耳机、有机蓝莓等），打开 App 即可看到饱满美观的列表；同时支持随时增删改查及重置示例数据。
- **界面结构（`activity_main.xml` + `item_cart_product.xml` + `dialog_product_form.xml`）**：
  1. **顶部暖色/浅渐变 Header 卡片**：展示应用标题「我的购物车」、在车商品种类数与总件数胶囊徽章（`5 种 · 9 件`），以及实时统计卡片（购物车总金额 `¥ xxx.xx`）。
  2. **搜索与操作栏（查）**：圆角搜索框支持按商品名称实时模糊筛选（`queryByKeyword`），右侧提供「+ 新增商品」快捷入口（与底部悬浮按钮呼应）。
  3. **商品列表区（`RecyclerView`）**：每张商品卡片包含：
     - 左侧圆角分类色块头像（带首字/矢量图标，不同分类对应柔和马卡龙底色）；
     - 中部：商品名称（粗体）、分类小徽章、单价标签（`单价 ¥99.00`）、小计金额（高亮橙色 `¥198.00`）；
     - 右侧/底部紧凑操作行：精致的圆角数量步进器（`−` / 数量 / `+`，点击直接 `update` 数据库并实时刷新小计与总价）、编辑图标按钮（弹出编辑表单修改名称/价格/数量）和删除图标按钮（带确认或 Snackbar 撤销提示）。
     - 列表为空时显示友好的空购物车引导视图与「恢复示例商品」按钮。
  4. **底部悬浮结算栏**：左侧显示「合计 ¥ xxx.xx（共 N 件）」，右侧为主色调圆角「+ 添加商品」或「去结算（演示清空/提示）」按钮与 FloatingActionButton 配合，避免底部遮挡。
- **核心类设计**：
  - `CartItem.java`：商品实体模型
  - `CartDbHelper.java`：`SQLiteOpenHelper` 建表与初始化数据
  - `CartDao.java`：封装 `insert`、`deleteById`、`update`、`queryAll`、`queryByName`
  - `CartAdapter.java`：`RecyclerView.Adapter`，处理单条卡片渲染、步进器防连点、编辑/删除回调
  - `MainActivity.java`：搜索监听、弹窗新增/编辑、总价汇总刷新、操作反馈

---

## 5. 程序 2 详细设计：`ModularContacts`（模块化联系人数据库）

- **包名**：`cn.itcast.modularcontacts`
- **视觉风格**：清朗靛蓝/青玉色科研数据风（背景 `#F3F6FB`，主色 `#2563EB` 钴蓝 + `#0D9488` 青绿辅助，突出“模块化分表 + ID 关联 + 多 Uri 路由”的信息架构美感）。
- **模块化数据库设计（`modular_contacts.db`，版本 `1`）**：
  将联系人资料按模块拆分为 **3 张独立表**，通过 `contact_id` 关联：
  1. **`contacts`（联系人基础模块表）**：
     - `_id` (`INTEGER PRIMARY KEY AUTOINCREMENT`) — 联系人唯一 ID
     - `name` (`TEXT NOT NULL`) — 姓名
     - `department` (`TEXT`) — 分组/部门（如“CS24-Demo”“项目组”“家人”）
  2. **`phones`（号码模块表）**：
     - `_id` (`INTEGER PRIMARY KEY AUTOINCREMENT`)
     - `contact_id` (`INTEGER NOT NULL`) — 关联 `contacts._id`
     - `phone_type` (`TEXT NOT NULL`) — 号码类型（如“手机”“工作”“备用”）
     - `phone_number` (`TEXT NOT NULL`) — 电话号码
  3. **`contact_notes`（扩展资料模块表）**：
     - `_id` (`INTEGER PRIMARY KEY AUTOINCREMENT`)
     - `contact_id` (`INTEGER NOT NULL`) — 关联 `contacts._id`
     - `email` (`TEXT`) — 邮箱
     - `remark` (`TEXT`) — 备注
  - 预置 5 位完整联系人数据（部分联系人包含 2 个电话号码，以体现 1 对多关联价值）。
- **自定义 `ContentProvider` 与多 `Uri` 路由（`ModularContactProvider.java`）**：
  - `AUTHORITY = "cn.itcast.modularcontacts.provider"`
  - 注册 5 个明确语义的 `Uri`（通过 `UriMatcher` 路由）：
    1. `content://cn.itcast.modularcontacts.provider/contacts` — 查询/插入 `contacts` 基础表（返回 `_id`, `name`, `department`）
    2. `content://cn.itcast.modularcontacts.provider/phones` — 查询/插入 `phones` 电话表（返回 `_id`, `contact_id`, `phone_type`, `phone_number`）
    3. `content://cn.itcast.modularcontacts.provider/notes` — 查询 `contact_notes` 扩展表（返回 `_id`, `contact_id`, `email`, `remark`）
    4. `content://cn.itcast.modularcontacts.provider/contact_summary` — **多表 ID 联合视图 Uri**（`JOIN contacts + phones + contact_notes ON contacts._id = contact_id`），直接读取每个联系人的 `contact_id`、姓名、电话列表与扩展信息
    5. `content://cn.itcast.modularcontacts.provider/contact_summary/#` — **按指定 ID 查询单个联系人完整信息 Uri**（通过末尾 `#` ID 号精准关联读取对应姓名、电话与备注）
- **界面结构（`activity_main.xml` + `item_contact_record.xml`）**：
  1. **顶部主题卡片**：标题「模块化联系人数据库」，副标题说明「3 表拆分 · contact_id 外键关联 · 多 Uri 路由查询」，右上角展示当前数据源统计徽章（如 `5 位联系人`）。
  2. **Uri 路由切换区（横向 ChipGroup / 分段按钮）**：
     - 4 个切换标签：`全部联系人(联合Uri)`、`基础表(/contacts)`、`电话表(/phones)`、`扩展表(/notes)`；
     - 下方配 **按 ID 精准查询栏**：输入 `contact_id`（如 `1`、`2`）点击「按 ID Uri 查询」，即调用 `.../contact_summary/<id>` 实时读取并高亮显示该联系人的姓名与电话。
     - **当前请求 Uri 展示条**：用等宽字体胶囊卡片显示此刻 `ContentResolver.query(...)` 实际调用的完整 `Uri` 字符串与关联表说明，截图效果清晰直观。
  3. **结果展示列表（`RecyclerView`）**：
     - 在**联合视图 / 按 ID 查询**模式下：卡片展示彩色圆形首字母头像、**姓名**、**ID 编号徽章（`ID #1`）**、分组标签、以及一条或多条**带类型徽章的电话号码**（手机/工作）和邮箱备注；点击可拨号提示/复制或删除。
     - 在**单表视图（`/contacts`、`/phones`、`/notes`）**模式下：卡片清晰呈现对应模块表的原始字段与外键 `contact_id`，直观证明数据确实按模块分表存放、通过 ID 关联。
  4. **新增联系人入口（FAB / 按钮）**：弹出「新建模块化联系人」表单，提交时依次通过 `/contacts` 插入主表获取新 `contact_id`、再通过 `/phones` 与 `/notes` 插入子表，完整闭环演示分表写入与多 Uri 读取。

---

## 6. 留给实现阶段决定的细节（Left to the Builder）
- 具体矢量图标 XML 路径与柔和色板微调（保持两款 App 色系区分明显、文字对比度充足）。
- RecyclerView `ItemAnimator` / 点击波纹与弹窗输入框校验细节（例如价格必须 > 0、数量 >= 1、姓名与电话非空校验）。
- Gradle Wrapper 文件可从本机现有项目 `E:\AndroidStudio\Project\ContentObserverDB` 复制或生成，确保离线/本地缓存即可编译。

---

## 7. 验证计划（Verification Plan）
1. 两款应用分别使用 `gradlew.bat assembleDebug` 编译通过，无错误。
2. 启动/连接 `Medium_Phone` 模拟器，使用 `adb install -r` 安装两个 APK。
3. 通过 `adb shell am start` 依次启动两款应用，并实操验证核心功能（购物车增删改查 + 总价更新；联系人切换不同 `Uri`、按 ID 查询、分表插入）。
4. 使用 `adb exec-out screencap -p` 截取多张实机页面（初始列表、编辑/新增弹窗、不同 `Uri` 切换状态），展示给用户审查 UI 满意后，再进入报告编写流程。
