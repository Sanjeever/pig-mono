# 快速开始

在本机启动内嵌管理端，完成首次登录。以下命令以仓库根目录为起点。

## 准备环境

- Java 17、Maven、Node.js 22.12+，以及 [pig-ui/package.json](../pig-ui/package.json) 锁定的 pnpm 版本。
- 已启动的 MySQL 8 和 Redis。

## 初始化数据库

在空的开发实例中导入 [db/pig_mono.sql](../db/pig_mono.sql)。脚本会创建 `pig_mono` 数据库、业务表、初始数据和 Quartz 使用的 `qrtz_*` 表。脚本包含 `DROP TABLE`，请在未初始化的实例中执行。

从仓库根目录启动 MySQL 客户端并连接该实例，然后执行以下命令。

```sql
SOURCE db/pig_mono.sql
```

后端默认启用 `dev`。按本机环境在 [application-dev.yml](../pig-boot/src/main/resources/application-dev.yml) 中填写 MySQL 和 Redis 的连接信息。

## 构建并登录

```sh
cd pig-ui
pnpm install --frozen-lockfile
pnpm build
cd ..
mvn -B -ntp -DskipTests=false clean verify
java -jar pig-boot/target/pig-boot.jar
```

Maven 打包会将 `pig-ui/dist` 原样嵌入 `pig-boot/target/pig-boot.jar`。首次导入初始数据后，打开 [http://localhost:9999/admin/](http://localhost:9999/admin/)，使用账号 `admin`、密码 `123456` 登录。

管理端热更新见[本地开发](development.md)，生产环境配置见[部署指南](deployment.md)。
