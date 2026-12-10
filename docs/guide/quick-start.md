# 快速开始

本页带你用最短步骤在本机构建并启动内嵌管理端，完成首次登录。下文所有命令均在仓库根目录执行。

## 1. 准备环境

确认本机已安装以下工具，并启动 MySQL 8 与 Redis 服务：

| 工具 / 服务 | 版本要求 | 说明 |
| --- | --- | --- |
| JDK | OpenJDK 17 | 编译与运行 `pig-boot` |
| Maven | 3.9+（与 Java 17 匹配） | 后端构建与校验 |
| Node.js | 22.12+ | 构建管理端与移动端 |
| pnpm | `12.16.1` | 锁定于 [pig-ui/package.json](../../pig-ui/package.json) |
| MySQL | 8.x | 推荐 8.4（与 CI 一致） |
| Redis | 7.x | 缓存与会话存储，默认使用 `database: 5` |

可通过 Corepack 启用仓库锁定的 pnpm 版本，并核对当前环境：

```sh
corepack enable
java -version
mvn -version
node -v
pnpm -v
```

## 2. 创建空数据库

连接 MySQL 后执行建库语句，无需手动导入 SQL 文件：

```sql
CREATE DATABASE pig_mono
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;
```

应用首次带 `--spring.flyway.enabled=true` 启动时，Flyway 会自动创建业务表、初始化基础数据，以及 Quartz 所需的 `qrtz_*` 表。

## 3. 配置数据库连接

后端默认激活 `dev` 环境，模板位于 [application-dev.yml](../../pig-boot/src/main/resources/application-dev.yml)。在仓库根目录新建 `config/application-dev.yml` 覆盖本机连接信息（修改为你自己的地址与密码）：

```yaml
# config/application-dev.yml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/pig_mono?characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&serverTimezone=GMT%2B8&allowMultiQueries=true&nullCatalogMeansCurrent=true&allowPublicKeyRetrieval=true
    username: root
    password: 'your-mysql-password'
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      database: 5
      password: ''
```

> [!TIP]
> Spring Boot 会自动优先读取当前工作目录下 `config/application-dev.yml`，避免改脏受跟踪的 `pig-boot/src/main/resources/application-dev.yml`。该目录目前未加入 `.gitignore`，提交代码时不要将其暂存。

如果你偏好通过命令行临时传入连接信息，也可以跳过建文件，在第 5 步启动时追加 `--spring.datasource.password=...` 等参数。

## 4. 构建管理端与后端

先构建 `pig-ui`，再运行 Maven 验证并打包：

```sh
cd pig-ui
pnpm install --frozen-lockfile
pnpm build
cd ..
mvn -B -ntp -DskipTests=false clean verify
```

这两步各自完成的事情：

- `pnpm build` 将前端输出到 `pig-ui/dist`。构建脚本默认设置 `NODE_OPTIONS=--max-old-space-size=8192`，请预留充足内存。
- `mvn -B -ntp -DskipTests=false clean verify` 执行 Java 格式校验、Checkstyle、单元测试（根 [pom.xml](../../pom.xml) 默认将 `skipTests` 设为 `true`，这里显式开启），并将 `pig-ui/dist` 同步进 `pig-boot/target/pig-boot.jar`。

> [!WARNING]
> 未先执行 `pnpm build` 直接打包会在 `pig-boot` 的 `prepare-package` 阶段失败，提示缺少 `pig-ui/dist/index.html`。

如果只做日常前后端开发、不需要先打完整 JAR，可安装前端依赖后直接跳到[本地开发](local-development.md)。

## 5. 启动并登录

在仓库根目录启动刚刚构建的 JAR，并显式开启 Flyway 迁移：

```sh
java -jar pig-boot/target/pig-boot.jar --spring.flyway.enabled=true
```

看到日志输出 Tomcat 在 `9999` 端口（context path `/admin`）启动完成且 Flyway 迁移 `V1` 成功，即可打开浏览器验证：

- 访问地址：`http://localhost:9999/admin/`
- 初始账号：`admin`
- 初始密码：`123456`

> [!NOTE]
> 仓库默认将 `spring.flyway.enabled` 设为 `false`，避免生产环境随应用启动误改库结构。首次建表或新增迁移脚本后，启动命令必须携带 `--spring.flyway.enabled=true`。

登录成功即完成初始化。如果遇到建表未执行、连接失败或内存不足，请查阅[常见问题](../reference/troubleshooting.md)。

---

[← 文档总览](../README.md) · [本地开发 →](local-development.md)
