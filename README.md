# PIG 模块化单体

本项目基于上游 [pig-mesh/pig](https://github.com/pig-mesh/pig) 4.2.0，将 Spring Boot 后端与 Vue 管理端整合在同一仓库中，后端以模块化单体运行。

感谢 [lltx（leng leng）](https://github.com/lltx) 和 [pig-mesh 团队](https://github.com/pig-mesh) 将 PIG 开源并持续维护。

`pig-boot` 统一启动认证、权限管理、代码生成和定时任务等后端模块。`pig-ui` 基于 PIG UI 4.2.0，使用 Vue 3、Element Plus、Vite 和哈希路由，支持随应用内嵌部署或独立部署。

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

准备 MySQL 8 和 Redis。在空的开发实例中导入 `db/pig_mono.sql`，创建 `pig_mono` 数据库并加载初始数据。Quartz 通过 JDBC 将调度数据存储在 MySQL 的小写 `qrtz_*` 表中。

后端默认启用 `dev`，开发配置直接写在 [application-dev.yml](pig-boot/src/main/resources/application-dev.yml)。生产部署时，将 [application-prod.yml](pig-boot/src/main/resources/application-prod.yml) 作为模板，在运行目录的 `config/application-prod.yml` 填写实际配置，并在启动命令中传入 `--spring.profiles.active=prod`。

| YAML 配置项 | 默认值或用途 |
| --- | --- |
| `spring.datasource.url` | MySQL JDBC 地址，生产模板默认连接 `127.0.0.1:3306/pig_mono` |
| `spring.datasource.username`、`spring.datasource.password` | `root`、空字符串 |
| `spring.datasource.hikari.*` | 主数据源连接池参数，默认使用 HikariCP 默认值 |
| `spring.datasource.dynamic.query-ds-enabled` | 启动时加载代码生成器的扩展数据源，默认开启 |
| `spring.datasource.dynamic.lazy` | 扩展数据源在首次使用时连接，默认开启 |
| `spring.data.redis.host`、`spring.data.redis.port`、`spring.data.redis.database` | `127.0.0.1`、`6379`、`5` |
| `spring.data.redis.password` | Redis 密码，默认空字符串 |
| `file.local.base-path` | 本地附件目录，默认 `./upload` |
| `security.encode-key` | 登录报文加密密钥，需与前端构建时的 `VITE_PWD_ENC_KEY` 一致 |
| `jasypt.encryptor.password` | 读取 `ENC(...)` 配置项的密码 |

## 默认登录账号

首次导入 `db/pig_mono.sql` 后，默认用户名为 `admin`，密码为 `123456`。

正式部署前请修改默认密码，配置数据库和 Redis 凭据，并更新 OAuth 客户端密钥。需要调整 OAuth 客户端时，同时设置前端构建使用的 `VITE_OAUTH2_*_CLIENT`。

## 内嵌部署

```sh
java -jar pig-boot/target/pig-boot.jar
```

打开 `http://localhost:9999/admin/`。管理页面和接口由同一个后端提供。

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

打开静态站点的 `/`。两种部署均使用哈希路由，接口前缀为 `/admin`。

## 移动端

[`pig-uniapp`](pig-uniapp/README.md) 提供 H5 和微信小程序入口，分别构建和部署，登录后使用 Pig 的账号与权限。

## 来源和许可证

本仓库沿用 Apache 2.0 许可证，保留上游作者、版权和第三方许可证信息。

- 上游版本对应的提交见[后端源码](https://github.com/pig-mesh/pig/tree/0d57d08ff047ee7ec2c224f6e5702c23851949c7)和[前端源码](https://github.com/pig-mesh/pig-ui/tree/ecdb12baaf81cbcd0ff68164ee0b1adbb5434f52)。
- 授权和版权信息见[许可证](LICENSE)和[归属声明](NOTICE)。
