# 本地开发

先按[快速开始](quick-start.md)准备 MySQL、Redis 和空数据库，再启动后端和管理端开发服务器。

## 项目结构

| 路径 | 职责 |
| --- | --- |
| [pig-boot](../pig-boot/) | 唯一 Spring Boot 启动模块，入口为 [PigBootApplication](../pig-boot/src/main/java/com/pig4cloud/pig/PigBootApplication.java)。 |
| [pig-auth](../pig-auth/) | OAuth2、登录和令牌。 |
| [pig-upms](../pig-upms/) | `pig-upms-api` 定义共享类型和进程内接口，`pig-upms-biz` 实现用户、权限等系统管理功能。 |
| [pig-common](../pig-common/) | 数据访问、安全、日志和文件等公共能力。 |
| [pig-visual](../pig-visual/) | `pig-codegen` 负责代码生成，`pig-quartz` 负责定时任务。 |
| [pig-ui](../pig-ui/) | Vue 3、Element Plus 和 Vite 构建的管理端。 |
| [pig-uniapp](../pig-uniapp/) | H5 和微信小程序，参见[移动端指南](mobile.md)。 |

后端模块运行在同一个进程中，跨模块调用沿用 Spring Bean 或应用事件。Java、MyBatis 和前端开发约定见 [AGENTS.md](../AGENTS.md)。

## 前后端联调

在 IDE 中运行 `PigBootApplication`，或启动已经构建的 `pig-boot/target/pig-boot.jar`。在程序参数中加入 `--spring.flyway.enabled=true`，启动时会验证已执行的迁移并应用新迁移。默认地址为 `http://localhost:9999/admin/`。

在另一个终端中，从仓库根目录启动管理端。

```sh
cd pig-ui
pnpm install --frozen-lockfile
pnpm dev
```

打开 [http://localhost:8888](http://localhost:8888)。Vite 将 `/admin/**` 代理至后端。在 `pig-ui/.env.development.local` 中可用 `VITE_BACKEND_URL` 修改代理目标，用 `VITE_PORT` 修改开发服务器端口。

## 数据库变更

在 [db/migration](../pig-boot/src/main/resources/db/migration/) 中按全局版本号新增 `V<版本>__<变更名>.sql`。随功能提交表结构、基础数据和菜单权限变更。已发布脚本的校验和记录在 `flyway_schema_history`，后续修正使用新版本。

## 常用检查

| 检查 | 目录 | 命令 |
| --- | --- | --- |
| Java 开发约定 | 仓库根目录 | `mvn -B -ntp validate` |
| 管理端代码与格式 | `pig-ui` | `pnpm lint` 和 `pnpm fmt:check` |
| 管理端构建、后端测试与打包 | 见[快速开始](quick-start.md) | 在 `pig-ui` 运行 `pnpm build`，再回到根目录运行 `mvn -B -ntp -DskipTests=false clean verify`。 |
| 移动端代码、格式与类型 | `pig-uniapp` | `pnpm lint`、`pnpm fmt:check` 和 `pnpm type-check` |

CI 的完整命令和执行目录见 [ci.yml](../.github/workflows/ci.yml)。
