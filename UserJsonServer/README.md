# 《移动应用开发》SQLite、Tomcat+JSON 与 XML 实验项目运行说明

本实验已将三个 Android 实验拆分为**三个独立 Android Studio 工程**，统一存放在 `E:\AndroidStudio\Project\`；独立版 Apache Tomcat 10.1 服务端与最终实验报告（Word + PDF）存放在 `D:\Antigravity\Sqlite和JSON实验报告\`。

## 一、交付文件清单

| 类型 | 路径 | 说明 |
| --- | --- | --- |
| **实验报告（Word）** | `D:\Antigravity\Sqlite和JSON实验报告\241046218_DemoUser_Sqlite和JSON的使用实验报告.docx` | 可直接编辑或提交 |
| **实验报告（PDF）** | `D:\Antigravity\Sqlite和JSON实验报告\241046218_DemoUser_Sqlite和JSON的使用实验报告.pdf` | 10 页定稿排版版 |
| **实验一工程（SQLite）** | `E:\AndroidStudio\Project\SqliteUserManager` | 浅紫微光卡片 UI · SQLite 增删改查（`com.lab.sqliteuser`） |
| **实验二工程（JSON/Test7）** | `E:\AndroidStudio\Project\JsonTomcatClient` | 黄金理财圆角英雄头图 + 悬浮表单 + 暗夜动态报文监视器（`com.lab.jsontomcat`） |
| **实验三工程（XML/Test6）** | `E:\AndroidStudio\Project\XmlDataExchange` | 深邃星空暗色工作室 UI · `XmlPullParser` + `XmlSerializer`（`com.lab.xmlparser`） |
| **独立 Tomcat 10.1** | `D:\Antigravity\Sqlite和JSON实验报告\tomcat\`（启动脚本：`start_tomcat.bat`） | 8080 端口已部署 `UserJsonServer` |
| **Tomcat Servlet 源码** | `D:\Antigravity\Sqlite和JSON实验报告\UserJsonServer\` | 含 `LoginServlet`、`RegisterServlet`、`TestServlet`、`web.xml` 及 `build_and_deploy.bat` |

## 二、如何自己演示运行

1. **启动本地 Tomcat 服务器（实验二必需）**：
   - 双击 `D:\Antigravity\Sqlite和JSON实验报告\start_tomcat.bat`。
   - 浏览器可访问 `http://localhost:8080/UserJsonServer/` 或 `http://localhost:8080/UserJsonServer/test` 查看 JSON 响应。
2. **用 Android Studio 分别打开三个独立工程**：
   - `E:\AndroidStudio\Project\SqliteUserManager`
   - `E:\AndroidStudio\Project\JsonTomcatClient`
   - `E:\AndroidStudio\Project\XmlDataExchange`
   - 三款应用的 APK 也已提前编译并安装到 `Medium_Phone` 模拟器上，开模拟器即可直接演示。
3. **实验二预置账号**：`tan / 123456`、`yan / 123456`、`zhangsan / 123`。
