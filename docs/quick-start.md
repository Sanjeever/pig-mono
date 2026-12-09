# 快速开始

在本机启动内嵌管理端，完成首次登录。以下命令以仓库根目录为起点。

## 准备环境

- Java 17、Maven、Node.js 22.12+，以及 [pig-ui/package.json](../pig-ui/package.json) 锁定的 pnpm 版本。
- 已启动的 MySQL 8 和 Redis。

## 初始化数据库

使用 MySQL 客户端创建一个空数据库。Flyway 会在应用首次启动时创建业务表、初始数据和 Quartz 使用的 `qrtz_*` 表。

```sql
CREATE DATABASE pig_mono CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

后端默认启用 `dev`。按本机环境在 [application-dev.yml](../pig-boot/src/main/resources/application-dev.yml) 中填写 MySQL 和 Redis 的连接信息。

## 构建并登录

```sh
cd pig-ui
pnpm install --frozen-lockfile
pnpm build
cd ..
mvn -B -ntp -DskipTests=false clean verify
java -jar pig-boot/target/pig-boot.jar --spring.flyway.enabled=true
```

Maven 打包会将 `pig-ui/dist` 原样嵌入 `pig-boot/target/pig-boot.jar`。迁移成功后，打开 [http://localhost:9999/admin/](http://localhost:9999/admin/)，使用账号 `admin`、密码 `123456` 登录。

管理端热更新见[本地开发](development.md)，生产环境配置见[部署指南](deployment.md)。
