# 游戏测试工具平台（Test Tool Platform）

面向北美 Slot 游戏测试团队的后台管理式测试辅助工具。集成 **ADB 设备管理**、**工作台（任务/工作记录）**、**快捷访问（链接 + 账号密码）** 三大模块，技术栈 Spring Boot + MySQL + Vue 3，参考若依（RuoYi）风格。

> 详细需求见 [需求文档.md](需求文档.md)。

## 架构概览

```
团队成员浏览器
   ├─ 普通业务 ──> 中心后端 server (Spring Boot, 团队共享, 固定部署) ── MySQL(共享)
   └─ 设备操作 ──> 本地代理 agent (每人本机 127.0.0.1 运行, 封装 adb/bundletool)
```

- **server/**：中心后端，承载 system（RBAC 鉴权）、quicklink、workbench、adb-meta（设备元数据）模块。团队共享一套数据。
- **agent/**：本地代理，每位成员在自己电脑运行，负责 ADB 设备/应用/AAB 转换；代理离线时前端禁用 ADB 功能并提示部署。
- **web/**：Vue 3 前端。
- **sql/**：建表与种子数据。

## 模块完成度

| 模块 | 状态 |
|---|---|
| M0 中心后端框架（登录/RBAC/动态菜单/Docker） | ✅ 已完成并验证 |
| M1 快捷访问（链接 + 账密 AES + 共享可见 + 审计） | ✅ 已完成并验证 |
| M2 工作台（任务 + 工作记录 + Excel 导出） | ✅ 已完成并验证 |
| 前端 Vue3（登录/动态菜单/快捷访问/工作台/ADB） | ✅ 已完成并验证 |
| M3-M5 本地代理（环境自检/设备/应用/安装包仓库/AAB转换） | ✅ 已完成并验证 |
| 本地代理 → 中心后端 元数据上报（团队可见历史） | ⏳ 待定（依赖代理-后端鉴权方案，见需求文档第 8 节）|

## 环境要求

| 组件 | 版本 | 用于 |
|---|---|---|
| JDK | 21+（已在 JDK 25 验证） | server / agent |
| Maven | 3.9+ | 构建 |
| MySQL | 8.x | 数据库 |
| Node.js | 18+ | 前端 |
| adb (Android Platform Tools) | 任意较新版本 | 本地代理（设备操作）|
| bundletool | 1.18.3 **首次启动自动下载** | 本地代理（AAB 转换）—— 不入库，代理首次启动后台下载到 `agent/tools/`，需联网一次（约31MB）|

> **拉取代码后请先运行环境自检**（见下），缺失项会给出安装指引，避免启动时静默失败。

## 快速开始

### 方式零：Windows 一键启动/关闭（本机开发体验最省事）
双击根目录的 `一键启动.bat`（在独立窗口启动 后端 / 代理 / 前端，约 1 分钟后自动打开浏览器），
用完双击 `一键关闭.bat` 一键停止。前提：已装好 JDK/Maven/Node/MySQL（先跑一次环境自检脚本）。

### 方式一：Docker（推荐，用于中心后端固定部署机器）
```bash
docker compose up -d
# 首次启动会自动建库、建表、写入种子数据
# 访问后端 API 文档： http://localhost:8080/doc.html
```

### 方式二：本地手动运行（开发）
```bash
# 1. 环境自检
./scripts/check-env.sh          # Linux/macOS
powershell scripts/check-env.ps1 # Windows

# 2. 初始化数据库（仅首次）
mysql -uroot -p --default-character-set=utf8mb4 < sql/01_schema.sql
mysql -uroot -p --default-character-set=utf8mb4 < sql/02_seed.sql

# 3. 启动后端
cd server && mvn spring-boot:run

# 4. 启动前端（另开一个终端）
cd web && npm install && npm run dev
# 访问： http://localhost:5173   默认 admin / admin123
```

> 前端开发服务器通过 Vite 代理 `/api` 到后端 `http://localhost:8080`，无需额外配置跨域。
> 若 `npm install` 报 “operation rejected by OS / 无法写入缓存”，多为杀软或 npm 缓存目录权限问题，
> 可加 `--cache <可写目录>` 重试，例如 `npm install --cache .npm-cache`。

### 方式三：启动本地代理（使用 ADB 功能时，每位成员各自运行）
```bash
cd agent && mvn spring-boot:run
# 仅监听 127.0.0.1:9527。启动会做环境自检，缺 adb/bundletool 会打印指引。
# 前端进入「ADB 管理」页会自动探测代理在线状态：
#   - 代理离线 → 显示部署引导，禁用设备操作
#   - 代理在线 → 启用 设备/应用管理、安装包仓库、AAB 转换
```

本地代理可配置项（环境变量）：

| 变量 | 说明 | 默认 |
|---|---|---|
| `ADB_PATH` | adb 可执行文件路径 | adb（依赖 PATH）|
| `BUNDLETOOL_PATH` | 手动指定 bundletool jar | 留空即可（自动下载到 `agent/tools/bundletool.jar`）|
| `BUNDLETOOL_AUTO_DOWNLOAD` | 是否允许自动下载 | true（离线环境可设 false）|
| `BUNDLETOOL_VERSION` | 自动下载的版本 | 1.18.3 |
| `BUNDLETOOL_URL` | 下载地址（`{ver}` 占位）| GitHub Releases（国内慢可换镜像）|
| `AGENT_STORAGE` | 安装包/转换产物存储目录（永久保留）| ./storage |
| `CENTRAL_URL` / `REPORT_ENABLED` | 中心后端地址 / 是否上报元数据 | http://localhost:8080 / false |

## 默认账号

| 账号 | 密码 | 角色 |
|---|---|---|
| admin | admin123 | 超级管理员（全部菜单+全部数据可见）|
| tester | admin123 | 测试工程师（业务菜单）|

## 关键配置（生产务必通过环境变量覆盖）

| 变量 | 说明 | 默认值 |
|---|---|---|
| `DB_HOST`/`DB_PORT`/`DB_NAME`/`DB_USER`/`DB_PASSWORD` | 数据库连接 | localhost/3306/test_tool/root/root |
| `JWT_SECRET` | JWT 签名密钥（≥32 字节）| 内置默认，**生产必改** |
| `AES_KEY` | 账密 AES 密钥（16/24/32 字节）| testToolAesKey16，**生产必改** |

## 技术说明

- **JDK 25 兼容性**：Spring Boot 3.4.1 默认 Lombok 1.18.36 在 JDK 25 上注解处理失效，已升级到 1.18.46 并在 `maven-compiler-plugin` 显式声明 `annotationProcessorPaths`。
- **MyBatis-Plus 3.5.9**：分页等依赖 JSqlParser 的拦截器已拆分到独立模块 `mybatis-plus-jsqlparser`，已在 pom 引入。
- **账密安全**：密码 AES 加密入库，列表默认不返回明文，仅通过 `查看/复制密码` 接口解密并写审计日志。
