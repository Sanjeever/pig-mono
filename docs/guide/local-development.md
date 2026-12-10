# 本地开发

完成[快速开始](quick-start.md)中的 MySQL、Redis 与空库准备后，可以按本页方式分别启动后端和管理端，获得前端热更新体验。

## 项目结构

所有后端模块编译后运行在同一个 Spring Boot 进程内，跨模块调用直接使用 Spring Bean 或应用事件，共享接口放在 `*-api` 模块。

| 目录 | 职责 |
| --- | --- |
| [pig-boot](../../pig-boot/) | 唯一启动模块，入口为 [PigBootApplication](../../pig-boot/src/main/java/com/pig4cloud/pig/PigBootApplication.java)，默认内嵌 `pig-ui/dist`。 |
| [pig-auth](../../pig-auth/) | OAuth2 授权服务、登录页模板、令牌签发与移动端鉴权。 |
| [pig-upms](../../pig-upms/) | `pig-upms-api` 存放共享实体与进程内接口，`pig-upms-biz` 实现用户、角色、菜单、字典等系统管理功能。 |
| [pig-common](../../pig-common/) | `pig-common-bom` 版本清单，以及核心工具、数据访问、安全、日志、对象存储、Excel、Swagger 等公共模块。 |
| [pig-visual](../../pig-visual/) | `pig-codegen` 代码生成器与 `pig-quartz` 定时任务。 |
| [pig-ui](../../pig-ui/) | Vue 3、Element Plus 与 Vite 构建的管理端。 |
| [pig-uniapp](../../pig-uniapp/) | 基于 uni-app 的 H5 和微信小程序入口，详见[移动端](mobile.md)。 |

## 常用本地地址

| 入口 | 地址 | 说明 |
| --- | --- | --- |
| 管理端（热更新） | `http://localhost:8888` | Vite 开发服务器，自动代理 `/admin/**` 至后端 |
| 后端服务 / 内嵌管理端 | `http://localhost:9999/admin/` | 打包过 `pig-ui/dist` 时可直接访问页面 |
| 接口文档（Knife4j） | `http://localhost:9999/admin/doc.html` | Swagger UI 位于 `/admin/swagger-ui.html` |
| 移动端 H5 | `http://localhost:9000/mobile/` | 需在 `pig-uniapp` 目录启动 `pnpm dev:h5` |

## 前后端热更新联调

### 终端 1：启动后端

在 IDE 中运行 [PigBootApplication](../../pig-boot/src/main/java/com/pig4cloud/pig/PigBootApplication.java)，并在 **Program arguments** 中填写：

```text
--spring.flyway.enabled=true
```

带上该参数后，每次启动都会校验已执行的迁移脚本并自动应用新版本。如果没有修改后端代码，也可以直接运行已构建的 JAR：

```sh
java -jar pig-boot/target/pig-boot.jar --spring.flyway.enabled=true
```

### 终端 2：启动管理端

在另一个终端进入 `pig-ui` 安装依赖并启动 Vite：

```sh
cd pig-ui
pnpm install --frozen-lockfile
pnpm dev
```

启动完成后浏览器会自动打开 `http://localhost:8888`。所有 `/admin` 及 `/admin/**` 请求（含 WebSocket）都会转发至 `VITE_BACKEND_URL`（默认 `http://127.0.0.1:9999`）。

需要修改本地端口、指向远程测试后端或附加灰度请求头时，新建 `pig-ui/.env.development.local`：

```dotenv
# pig-ui/.env.development.local
VITE_PORT=8888
VITE_BACKEND_URL=http://127.0.0.1:9999
# 可选：注入 VERSION 请求头用于灰度路由
# VITE_GRAY_VERSION=dev
```

## 新增数据库迁移

表结构、基础数据与菜单权限变更统一放在 [pig-boot/src/main/resources/db/migration](../../pig-boot/src/main/resources/db/migration/)，命名遵循 Flyway 版本规范：

```text
V<全局递增版本号>__<小写下划线描述>.sql
```

注意版本号与描述之间是**双下划线** `__`。例如当前仓库包含 `V1__initialize_pig_mono.sql`，下一条迁移命名为 `V2__create_asset_ledger.sql`。

> [!WARNING]
> 已执行或已发布的迁移脚本不要回头编辑。Flyway 会在 `flyway_schema_history` 表中校验文件 checksum，任何修改都会导致启动失败；修正表结构或数据请新增下一个版本文件。

## 格式化与检查命令

提交代码前按改动范围运行对应命令，完整流水线定义见 [ci.yml](../../.github/workflows/ci.yml)。

### 后端（仓库根目录）

```sh
# 自动按 spring-javaformat 格式化 Java 代码
mvn -B -ntp spring-javaformat:apply

# 检查 Java 格式与 Checkstyle 规则
mvn -B -ntp validate
```

### 管理端（`pig-ui` 目录）

```sh
cd pig-ui

# 检查脚本规范与代码格式
pnpm lint
pnpm fmt:check

# 自动修复可修复问题并格式化
pnpm lint:fix
pnpm fmt
```

### 移动端（`pig-uniapp` 目录）

```sh
cd pig-uniapp

# 检查脚本规范、格式与 TypeScript 类型
pnpm lint
pnpm fmt:check
pnpm type-check

# 自动修复并格式化
pnpm lint:fix
pnpm fmt
```

### 全量构建与测试（仓库根目录）

当改动同时涉及管理端和后端，或准备交付验证时执行：

```sh
cd pig-ui && pnpm build && cd ..
mvn -B -ntp -DskipTests=false clean verify
```

---

[← 快速开始](quick-start.md) · [二次开发（上）：后端模块 →](backend-module.md)
