# 配置速查

集中查询 `pig-boot`、`pig-ui` 与 `pig-uniapp` 的常用配置键、默认值与跨端联动关系。配置源文件见 [application.yml](../../pig-boot/src/main/resources/application.yml)、[application-prod.yml](../../pig-boot/src/main/resources/application-prod.yml) 与 [pig-ui/.env](../../pig-ui/.env)。

## 跨端联动配置

修改左侧任一配置时，同步更新右侧对应项并重新构建前端（移动端改动对应端环境变量）：

| 后端配置 | 联动目标 | 说明 |
| --- | --- | --- |
| `security.encode-key` | `pig-ui` 的 `VITE_PWD_ENC_KEY` | 登录报文及接口加解密密钥，默认均为 `thanks,pig4cloud` |
| `sys_oauth_client_details` 客户端密钥 | `pig-ui` 的 `VITE_OAUTH2_*_CLIENT` | 前端格式为 `客户端ID:密钥` |
| `server.port`（默认 `9999`） | `pig-ui` / `pig-uniapp` 的 `VITE_BACKEND_URL` | 本地开发代理目标端口 |
| `spring.servlet.multipart.max-file-size` / `max-request-size` | Nginx `client_max_body_size` | 上传大小上限，默认均为 `100MB` / `100m` |
| `pig.mobile-auth.h5-origin` | 移动端 H5 访问来源 | 需与浏览器实际协议、域名和端口一致，不含路径 |

## 后端配置（`pig-boot`）

Spring Boot 支持通过 YAML、命令行参数（`--key=value`）或环境变量覆盖以下键名。

### 服务与内嵌前端

| 配置项 | 环境变量 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `server.port` | `SERVER_PORT` | `9999` | HTTP 监听端口 |
| `server.servlet.context-path` | `SERVER_SERVLET_CONTEXT_PATH` | `/admin` | 全局接口与内嵌页面前缀 |
| `spring.profiles.active` | `SPRING_PROFILES_ACTIVE` | `dev` | 激活环境，生产使用 `prod` |
| `pig.ui.embedded` | `PIG_UI_EMBEDDED` | `true` | 是否由后端直接提供打包的 `pig-ui/dist`，独立部署设为 `false` |
| `spring.flyway.enabled` | `SPRING_FLYWAY_ENABLED` | `false` | 是否在启动时执行 Flyway 迁移，生产保持 `false` |
| `spring.servlet.multipart.max-file-size` | — | `100MB` | 单个上传文件大小上限 |
| `spring.servlet.multipart.max-request-size` | — | `100MB` | 单次上传请求大小上限 |

### 数据源与 Redis

| 配置项 | 环境变量 | 默认值 / 模板值 | 说明 |
| --- | --- | --- | --- |
| `spring.datasource.url` | `SPRING_DATASOURCE_URL` | `127.0.0.1:3306/pig_mono` | MySQL JDBC 连接串 |
| `spring.datasource.username` | `SPRING_DATASOURCE_USERNAME` | `root` | MySQL 用户名 |
| `spring.datasource.password` | `SPRING_DATASOURCE_PASSWORD` | 空字符串 | MySQL 密码 |
| `spring.datasource.hikari.*` | — | HikariCP 默认值 | 主数据源连接池参数 |
| `spring.datasource.dynamic.query-ds-enabled` | — | `true` | 启动时加载代码生成器配置的扩展数据源 |
| `spring.datasource.dynamic.lazy` | — | `true` | 扩展数据源在首次使用时建立连接 |
| `spring.data.redis.host` | `SPRING_DATA_REDIS_HOST` | `127.0.0.1` | Redis 主机地址 |
| `spring.data.redis.port` | `SPRING_DATA_REDIS_PORT` | `6379` | Redis 端口 |
| `spring.data.redis.database` | `SPRING_DATA_REDIS_DATABASE` | `5` | Redis 数据库编号 |
| `spring.data.redis.password` | `SPRING_DATA_REDIS_PASSWORD` | 空字符串 | Redis 密码 |

### 安全、文件与文档

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `security.encode-key` | `thanks,pig4cloud` | 登录报文加密密钥，需与 `VITE_PWD_ENC_KEY` 一致 |
| `jasypt.encryptor.password` | `pig` | 解密 `ENC(...)` 配置值使用的口令 |
| `file.type` | `local` | 附件存储类型 |
| `file.local.base-path` | `./upload` | 本地附件根目录（相对于运行目录） |
| `swagger.enabled` | `true` | 开关 OpenAPI / Knife4j 接口文档，见 [openapi-config.yaml](../../pig-common/pig-common-swagger/src/main/resources/openapi-config.yaml) |
| `mybatis-plus.mapper-locations` | `classpath*:/mapper/*Mapper.xml` | Mapper XML 扫描路径（匹配 `mapper/` 下单层目录） |

### 移动端鉴权

启用移动端登录时配置以下四项（定义见 [MobileAuthProperties.java](../../pig-auth/src/main/java/com/pig4cloud/pig/auth/mobile/MobileAuthProperties.java)）：

| 配置项 | 环境变量 | 要求与说明 |
| --- | --- | --- |
| `pig.mobile-auth.enabled` | `PIG_MOBILEAUTH_ENABLED` | 设为 `true` 启用移动端鉴权 |
| `pig.mobile-auth.h5-origin` | `PIG_MOBILEAUTH_H5ORIGIN` | H5 来源（协议 + 主机 + 可选端口），不含路径；非 `localhost` 必须 HTTPS |
| `pig.mobile-auth.h5-client-secret` | `PIG_MOBILEAUTH_H5CLIENTSECRET` | H5 OAuth 客户端密钥，至少 32 位 Base64URL 字符 |
| `pig.mobile-auth.weixin-client-secret` | `PIG_MOBILEAUTH_WEIXINCLIENTSECRET` | 小程序 OAuth 客户端密钥，至少 32 位 Base64URL 字符且与 H5 密钥不同 |

## 管理端环境变量（`pig-ui`）

本地覆盖写入 `pig-ui/.env.development.local`，生产构建覆盖写入 `pig-ui/.env.production.local`。

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `VITE_PORT` | `8888` | Vite 开发服务器端口 |
| `VITE_OPEN` | `true` | 启动 `pnpm dev` 时是否自动打开浏览器 |
| `VITE_BACKEND_URL` | `http://127.0.0.1:9999` | 开发代理 `/admin` 目标地址 |
| `VITE_GRAY_VERSION` | 未设置 | 开发或联调时附加的 `VERSION` 灰度请求头 |
| `VITE_PWD_ENC_KEY` | `thanks,pig4cloud` | 密码与报文加密密钥，需与后端 `security.encode-key` 一致 |
| `VITE_OAUTH2_PASSWORD_CLIENT` | `pig:pig` | 密码模式 OAuth2 客户端（`ID:密钥`） |
| `VITE_OAUTH2_MOBILE_CLIENT` | `app:app` | 短信登录 OAuth2 客户端（`ID:密钥`） |
| `VITE_OAUTH2_SOCIAL_CLIENT` | `social:social` | 社交登录 OAuth2 客户端（`ID:密钥`） |
| `VITE_WEBSOCKET_ENABLE` | `false` | 是否开启消息 WebSocket 连接 |
| `VITE_REQUEST_TIMEOUT` | `50000` | Axios 请求超时时间（毫秒） |

## 移动端环境变量（`pig-uniapp`）

写入 `pig-uniapp/.env.development.local` 或 `pig-uniapp/.env.production.local`。

| 变量 | 默认值 | 适用端 | 说明 |
| --- | --- | --- | --- |
| `VITE_BACKEND_URL` | `http://localhost:9999` | H5 开发 | Vite 代理 `/admin` 的后端地址 |
| `VITE_WX_APP_ID` | 空字符串 | 微信小程序 | 小程序 `AppID`，在 [manifest.config.ts](../../pig-uniapp/manifest.config.ts) 中注入 |
| `VITE_API_ORIGIN` | 未设置 | 微信小程序 | 已登记为合法 `request` 域名的 HTTPS 来源，省略 `/admin` |

---

[← 部署指南](../guide/deployment.md) · [常见问题 →](troubleshooting.md)
