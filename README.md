# PIG 模块化单体

A modular monolith distribution of PIG, combining the Spring Boot backend and Vue admin frontend in a single repository.

`pig-boot` 是唯一 Spring Boot 应用。Maven 保留认证、权限管理、代码生成、Quartz 和公共模块。`pig-ui` 基于 PIG UI 4.2.0，使用 Vue 3、Element Plus、Vite 和 Hash 路由。

## 构建

使用 Java 17、Maven、Node.js 22.12+ 和 `pig-ui/package.json` 锁定的 pnpm 版本。在仓库根目录执行以下命令。

```sh
cd pig-ui
pnpm install --frozen-lockfile
pnpm build
cd ..
mvn -B -ntp -DskipTests=false clean verify
```

构建生成 `pig-boot/target/pig-boot.jar` 和 `pig-ui/dist`。Maven 打包会原样嵌入 `dist`，缺少前端构建时会提示先运行 `pnpm build`。

## 前端开发

启动 `pig-boot` 后，在仓库根目录执行以下命令。

```sh
cd pig-ui
pnpm install --frozen-lockfile
pnpm dev
```

打开 `http://localhost:8888`。Vite 将 `/admin/**` 代理至 `pig-boot`。如需连接其他后端，在 `pig-ui/.env.development.local` 设置 `VITE_BACKEND_URL`。

## 运行依赖

准备 MySQL 8 和 Redis。在空的开发实例中导入 `db/pig.sql`。脚本会重建同名表，适用于初始化。Quartz 继续使用 JDBC JobStore。在表名区分大小写的系统上，初始化 MySQL 实例时使用 `lower_case_table_names=1`，使种子表和 Quartz 查询匹配。

| 环境变量 | 默认值或用途 |
| --- | --- |
| `PIG_DB_HOST`、`PIG_DB_PORT`、`PIG_DB_NAME` | `127.0.0.1`、`3306`、`pig` |
| `PIG_DB_USER`、`PIG_DB_PASSWORD` | `root`、空。按实例设置生产凭据 |
| `PIG_DB_URL` | 可覆盖完整 JDBC URL |
| `PIG_REDIS_HOST`、`PIG_REDIS_PORT`、`PIG_REDIS_DATABASE` | `127.0.0.1`、`6379`、`5` |
| `PIG_REDIS_PASSWORD` | Redis 密码，默认空 |
| `PIG_FILE_BASE_PATH` | 本地附件目录，默认 `./upload` |
| `PIG_ENCODE_KEY` | 登录报文加密密钥，需与前端构建时的 `VITE_PWD_ENC_KEY` 一致 |
| `PIG_JASYPT_PASSWORD` | 读取 `ENC(...)` 配置项的密码 |

## 默认登录账号

首次导入 `db/pig.sql` 后，默认用户名为 `admin`，密码为 `123456`。

正式部署前请修改默认密码，配置数据库和 Redis 凭据，并更新 OAuth 客户端密钥。需要调整 OAuth 客户端时，同时设置前端构建使用的 `VITE_OAUTH2_*_CLIENT`。

## 内嵌部署

```sh
java -jar pig-boot/target/pig-boot.jar
```

打开 `http://localhost:9999/admin/`。管理页面和 API 由同一个后端提供。

## 前端独立部署

```sh
java -jar pig-boot/target/pig-boot.jar --pig.ui.embedded=false
```

用静态站点发布同一份 `pig-ui/dist` 到站点根目录。将同源 `/admin/**` 原路径转发给后端，并清除外部请求携带的 `from` 标头。以下示例用于 Nginx 的 `server` 块，`root` 指向发布目录。按业务要求设置上传大小限制。

```nginx
root /srv/pig-ui/dist;
index index.html;
client_max_body_size 100m;

location /admin/ {
    proxy_pass http://127.0.0.1:9999;
    proxy_set_header Host $host;
    proxy_set_header from "";
}

location / {
    try_files $uri $uri/ =404;
}
```

打开静态站点的 `/`。两种部署均使用 Hash 路由，API 前缀为 `/admin`。

## 来源和许可证

本仓库基于 PIG 4.2.0，沿用 Apache 2.0 许可证，保留上游作者、版权和第三方许可证信息。[后端源码基线](https://github.com/pig-mesh/pig/tree/0d57d08ff047ee7ec2c224f6e5702c23851949c7) · [前端源码基线](https://github.com/pig-mesh/pig-ui/tree/ecdb12baaf81cbcd0ff68164ee0b1adbb5434f52) · [LICENSE](LICENSE) · [NOTICE](NOTICE)
