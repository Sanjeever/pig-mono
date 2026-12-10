# 部署指南

管理端支持**内嵌部署**和**独立部署**，两种方式共用同一份 `pig-boot.jar` 与 `pig-ui/dist`。下文假设生产服务器运行目录为 `/opt/pig-mono`，已将构建好的 `pig-boot/target/pig-boot.jar` 复制到 `/opt/pig-mono/pig-boot.jar`。

## 1. 上线前安全核对

对外提供访问前先确认四件事：

- [ ] 修改初始管理员 `admin` 的默认密码 `123456`。
- [ ] 为 MySQL、Redis 配置独立凭据，不要沿用模板空密码或默认密码。
- [ ] 替换 `security.encode-key`（默认 `thanks,pig4cloud`）和 `jasypt.encryptor.password`（默认 `pig`）。修改 `security.encode-key` 时，**重新构建 `pig-ui` 前同步更新 `VITE_PWD_ENC_KEY`**。
- [ ] 更新数据库中的 OAuth2 客户端密钥。调整管理端 OAuth2 客户端时，重新构建 `pig-ui` 前同步更新对应的 `VITE_OAUTH2_*_CLIENT`，格式为 `客户端ID:密钥`。

在 `pig-ui/.env.production.local` 中覆盖构建期前端变量（示例）：

```dotenv
# pig-ui/.env.production.local
VITE_PWD_ENC_KEY='替换为16位密钥'
VITE_OAUTH2_PASSWORD_CLIENT='pig:替换为新密钥'
VITE_OAUTH2_MOBILE_CLIENT='app:替换为新密钥'
VITE_OAUTH2_SOCIAL_CLIENT='social:替换为新密钥'
```

## 2. 构建发布产物

在构建机仓库根目录执行：

```sh
cd pig-ui
pnpm install --frozen-lockfile
pnpm build
cd ..
mvn -B -ntp -DskipTests=false clean verify
```

产物位于：

- 后端可执行 JAR（已内嵌前端）：`pig-boot/target/pig-boot.jar`
- 前端静态目录（独立部署使用）：`pig-ui/dist`

## 3. 编写生产配置

基于模板 [application-prod.yml](../../pig-boot/src/main/resources/application-prod.yml)，在运行目录新建 `/opt/pig-mono/config/application-prod.yml`：

```yaml
# /opt/pig-mono/config/application-prod.yml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://127.0.0.1:3306/pig_mono?characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&serverTimezone=GMT%2B8&allowMultiQueries=true&nullCatalogMeansCurrent=true&allowPublicKeyRetrieval=true
    username: pig_app
    password: '替换为运行账号密码'
    # 按负载可补充 hikari 连接池配置，不填则沿用 HikariCP 默认值
    # dynamic:
    #   query-ds-enabled: true  # 默认开启，启动时加载代码生成器配置的扩展数据源
    #   lazy: true              # 默认开启，扩展数据源首次使用时建立连接
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      database: 5
      password: '替换为 Redis 密码'

security:
  # 必须与构建 pig-ui 时的 VITE_PWD_ENC_KEY 保持一致
  encode-key: '替换为16位密钥'

file:
  local:
    # 本地附件存储路径，建议使用绝对路径或持久卷
    base-path: /var/lib/pig-mono/upload

jasypt:
  encryptor:
    # 解密配置文件中 ENC(...) 密文时使用
    password: '替换为强口令'
```

完整配置项与环境变量映射见[配置速查](../reference/configuration.md)。

## 4. 迁移数据库

首次部署先在 MySQL 8 创建空库：

```sql
CREATE DATABASE pig_mono
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;
```

应用默认关闭启动迁移，生产环境建议拆分账号权限：使用具备 DDL 权限的迁移账号执行 Flyway CLI，应用运行时使用仅具日常读写权限的 `pig_app` 账号。

每次发布时，在对应版本仓库根目录取出 [pig-boot/src/main/resources/db/migration](../../pig-boot/src/main/resources/db/migration/) 并执行迁移：

**Bash / zsh：**

```sh
export FLYWAY_URL="jdbc:mysql://127.0.0.1:3306/pig_mono?useSSL=false&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true"
export FLYWAY_USER="pig_migrator"
export FLYWAY_PASSWORD="替换为迁移账号密码"

flyway \
  -locations=filesystem:pig-boot/src/main/resources/db/migration \
  -placeholderReplacement=false \
  -validateMigrationNaming=true \
  migrate
```

**PowerShell：**

```powershell
$env:FLYWAY_URL = 'jdbc:mysql://127.0.0.1:3306/pig_mono?useSSL=false&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true'
$env:FLYWAY_USER = 'pig_migrator'
$env:FLYWAY_PASSWORD = '替换为迁移账号密码'

flyway `
  -locations=filesystem:pig-boot/src/main/resources/db/migration `
  -placeholderReplacement=false `
  -validateMigrationNaming=true `
  migrate
```

确认迁移全部成功后再启动应用。

## 5. 选择部署方式

| 对比项 | 内嵌部署 | 独立部署 |
| --- | --- | --- |
| 运维复杂度 | 低，单进程同时提供页面与接口 | 中，需额外部署 Nginx 或静态托管 |
| 静态资源性能 | 由 Spring Boot 内嵌 Tomcat 提供 | 由 Nginx 直接分发并配合缓存 / 压缩 |
| 管理端入口 | `http://<host>:9999/admin/` | `https://<domain>/` |
| 接口前缀 | `/admin` | `/admin`（同源反向代理至后端 `9999`） |

### 方式 A：内嵌部署

管理端随 JAR 提供。需要在前台检查启动时，从 `/opt/pig-mono` 运行：

```sh
cd /opt/pig-mono
java -jar pig-boot.jar --spring.profiles.active=prod --spring.flyway.enabled=false
```

打开 `http://localhost:9999/admin/` 访问管理端。如果前方仍挂载了反向代理，同样记得清除外部请求携带的 `from` 请求头。

### 方式 B：独立部署（推荐用于生产公网）

在 `/opt/pig-mono/config/application-prod.yml` 中关闭内嵌页面映射：

```yaml
pig:
  ui:
    embedded: false
```

后端启动命令与内嵌部署相同。将 `pig-ui/dist` 复制到 `/srv/pig-ui/dist`，并在 Nginx 中配置同源代理：

```nginx
server {
    listen 80;
    server_name admin.example.com;

    root /srv/pig-ui/dist;
    index index.html;

    # 需与后端 spring.servlet.multipart.max-file-size / max-request-size（默认 100MB）对齐
    client_max_body_size 100m;

    location /admin/ {
        # 末尾不加斜杠，保留 /admin/ 前缀原样转发给 pig-boot
        proxy_pass http://127.0.0.1:9999;
        proxy_set_header Host $host;
        # 必须清空外部请求携带的 from 头，防止绕过内部调用校验
        proxy_set_header from "";
    }

    location / {
        try_files $uri $uri/ =404;
    }
}
```

> [!WARNING]
> 切勿省略 `proxy_set_header from "";`，也不要在 `proxy_pass http://127.0.0.1:9999;` 末尾追加 `/`，否则会剥离后端所需的 `/admin` 上下文前缀。

打开站点根目录 `/`（如 `http://admin.example.com/`）访问管理端。若需同时发布移动端 H5，可参考[移动端 · Nginx 部署](mobile.md#构建与-nginx-部署)。

## 6. 后端运行与日志

在使用 systemd 的 Linux 服务器上，内嵌部署和独立部署都可以用同一个 `pig-mono.service` 管理后端。先完成数据库迁移，并停止此前为检查启动而运行的实例，释放 `9999` 端口。

### 用 systemd 运行后端

首次部署时创建专用系统账号，并为日志和上传目录授予写权限。示例沿用前文的文件路径，上传路径以实际配置为准。

```sh
sudo useradd --system --user-group --no-create-home pig-mono
sudo install -d -o pig-mono -g pig-mono -m 0750 \
  /opt/pig-mono/logs/pig-boot /var/lib/pig-mono/upload
sudo chown root:pig-mono /opt/pig-mono/pig-boot.jar \
  /opt/pig-mono/config /opt/pig-mono/config/application-prod.yml
sudo chmod 0750 /opt/pig-mono/config
sudo chmod 0640 /opt/pig-mono/pig-boot.jar /opt/pig-mono/config/application-prod.yml
```

`pig-mono` 需要能进入 `/opt/pig-mono`。如果此前用其他账号启动过后端，也要把已生成的日志和上传文件交给 `pig-mono` 管理，避免服务重启后无法继续写入。

创建 `/etc/systemd/system/pig-mono.service`。`WorkingDirectory` 指定生产配置和相对日志路径的基准目录。示例使用 `/usr/bin/java`，请用 `command -v java` 和 `java -version` 确认服务器上 Java 17 的可执行文件路径。

```ini
[Unit]
Description=PIG Mono Backend

[Service]
Type=simple
User=pig-mono
Group=pig-mono
WorkingDirectory=/opt/pig-mono
ExecStart=/usr/bin/java -jar /opt/pig-mono/pig-boot.jar --spring.profiles.active=prod --spring.flyway.enabled=false
SuccessExitStatus=143
Restart=on-failure
RestartSec=5s
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
```

`SuccessExitStatus=143` 将 JVM 收到 `SIGTERM` 后返回的退出码 `143` 记为正常退出。 [Spring Boot 服务部署说明](https://docs.spring.io/spring-boot/how-to/deployment/installing.html)

首次安装时加载服务配置、立即启动并设为开机自启：

```sh
sudo systemctl daemon-reload
sudo systemctl enable --now pig-mono
```

| 操作 | 命令 |
| --- | --- |
| 查看状态 | `sudo systemctl status pig-mono` |
| 启动已停止的服务 | `sudo systemctl start pig-mono` |
| 重启服务 | `sudo systemctl restart pig-mono` |
| 停止服务 | `sudo systemctl stop pig-mono` |

更新 JAR 或 `application-prod.yml` 后重启服务。修改 `.service` 文件后先执行 `sudo systemctl daemon-reload`，再重启服务。

### 查看后端日志

用 systemd 启动时，控制台日志写入系统 journal。启动失败时先执行 `systemctl status`，再查最近的 journal 日志，定位 Java 路径、运行账号、目录权限或应用启动异常。

| 场景 | 命令 |
| --- | --- |
| 查看最近 200 条服务日志 | `sudo journalctl -u pig-mono -n 200 --no-pager` |
| 跟踪实时服务日志 | `sudo journalctl -u pig-mono -f` |
| 查询最近 30 分钟 | `sudo journalctl -u pig-mono --since "30 minutes ago"` |
| 跟踪应用日志文件 | `sudo tail -F /opt/pig-mono/logs/pig-boot/debug.log` |
| 跟踪应用错误文件 | `sudo tail -F /opt/pig-mono/logs/pig-boot/error.log` |

项目的 Logback 配置同时写入控制台和滚动文件。`debug.log` 收录应用常规日志，包括 `INFO` 和 `WARN`。`error.log` 单独收录 `ERROR`。文件按日期和大小滚动，历史归档为对应月份目录下的 `.log.gz` 文件。 [Logback 配置](../../pig-boot/src/main/resources/logback-spring.xml)

### 临时后台运行

使用 `nohup` 临时后台运行时，沿用上面的运行账号和目录。先确认 systemd 服务及其他后端实例已停止。在服务器上执行：

```sh
sudo -u pig-mono sh <<'SH'
cd /opt/pig-mono || exit 1
nohup /usr/bin/java -jar pig-boot.jar --spring.profiles.active=prod --spring.flyway.enabled=false \
  </dev/null >>logs/pig-boot/console.log 2>&1 &
echo "$!"
SH
```

记录输出的 PID。用 `sudo tail -F /opt/pig-mono/logs/pig-boot/console.log` 查看控制台日志。停止前用 `ps -p PID -o pid,user,args` 确认 PID 仍对应本次启动的 `pig-boot.jar`，再运行 `sudo -u pig-mono kill -TERM PID`。将两条命令中的 `PID` 换成记录的值。`nohup` 启动的进程需要手动重启，切回 systemd 前应先停止该进程。

## 7. 发布验收

两种部署均使用哈希路由（Hash Router），接口前缀统一为 `/admin`。交付前分别验证：

1. 确认后端已完成启动。使用 systemd 时，检查服务状态和启动日志，确认没有持续重启。
2. 使用账号密码登录成功，确认未出现报文解密或 OAuth 客户端错误。
3. 进入任意业务列表页并刷新浏览器，页面正常加载且 `/admin/**` 接口返回成功。
4. 若业务涉及文件上传，测试接近上限的文件以确认 Nginx 与后端大小限制一致。

---

[← 移动端](mobile.md) · [配置速查 →](../reference/configuration.md)
