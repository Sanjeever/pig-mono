# 部署指南

管理端支持内嵌部署和独立部署。两种方式使用同一个 `pig-boot.jar` 和同一份 `pig-ui/dist`，构建顺序见[快速开始](quick-start.md)。

## 生产配置

准备 MySQL 8 和 Redis。全新实例使用 [db/pig_mono.sql](../db/pig_mono.sql) 初始化业务表和小写 `qrtz_*` 表，Quartz 通过 JDBC 保存调度数据。将 [application-prod.yml](../pig-boot/src/main/resources/application-prod.yml) 作为模板，在运行目录创建 `config/application-prod.yml`，填写实际配置。以下启动命令均在该运行目录执行，并假定 JAR 已复制为 `pig-boot.jar`。

| 配置项 | 用途 |
| --- | --- |
| `spring.datasource.url` | MySQL JDBC 地址。模板默认连接 `127.0.0.1:3306/pig_mono`。 |
| `spring.datasource.username`、`spring.datasource.password` | MySQL 用户名和密码。 |
| `spring.datasource.hikari.*` | 主数据源连接池参数，沿用 HikariCP 默认值。 |
| `spring.datasource.dynamic.query-ds-enabled` | 启动时加载代码生成器配置的扩展数据源，默认开启。 |
| `spring.datasource.dynamic.lazy` | 扩展数据源在首次使用时连接，默认开启。 |
| `spring.data.redis.host`、`spring.data.redis.port`、`spring.data.redis.database` | Redis 地址、端口和数据库编号。模板默认使用 `127.0.0.1`、`6379` 和 `5`。 |
| `spring.data.redis.password` | Redis 密码。 |
| `file.local.base-path` | 本地附件目录，默认为运行目录下的 `./upload`。 |
| `security.encode-key` | 登录报文加密密钥，需与管理端构建时的 `VITE_PWD_ENC_KEY` 一致。 |
| `jasypt.encryptor.password` | 解密 `ENC(...)` 配置项的密码。 |

对外开放前，修改初始管理员密码，配置数据库和 Redis 凭据，并更新 OAuth 客户端密钥。调整管理端 OAuth 客户端时，在重新构建前同步更新相应的 `VITE_OAUTH2_*_CLIENT`，格式为 `客户端 ID:密钥`。

## 内嵌部署

```sh
java -jar pig-boot.jar --spring.profiles.active=prod
```

打开 [http://localhost:9999/admin/](http://localhost:9999/admin/)。管理页面和接口由同一个后端提供。

## 独立部署

```sh
java -jar pig-boot.jar --spring.profiles.active=prod --pig.ui.embedded=false
```

将 `pig-ui/dist` 发布到静态站点根目录。同源请求的 `/admin/**` 须保留原路径转发给后端，并清除外部请求携带的 `from` 请求头。以下配置放在 Nginx 的 `server` 块中，`root` 指向发布目录。按业务要求同时设置代理和后端的上传大小限制。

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

打开静态站点的 `/`。两种部署均使用哈希路由，接口前缀为 `/admin`。分别登录并刷新一个管理页面，确认页面正常加载且接口请求成功。
