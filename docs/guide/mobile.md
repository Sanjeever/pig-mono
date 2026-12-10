# 移动端

[pig-uniapp](../../pig-uniapp/) 提供 H5 与微信小程序两个入口，复用现有 Pig 账号体系与权限。开始前请确保后端已按[快速开始](quick-start.md)运行起来。

## 1. 安装依赖

使用 Node.js 22.12+ 与锁定的 `pnpm@12.16.1`（见 [pig-uniapp/package.json](../../pig-uniapp/package.json)）：

```sh
cd pig-uniapp
pnpm install --frozen-lockfile
```

## 2. 配置后端移动端鉴权

后端默认关闭移动端鉴权，启动 `pig-boot` 前需先准备两个**互不相同、至少 32 位**的 Base64URL 客户端密钥。运行下面命令两次即可生成：

```sh
node -e "console.log(require('crypto').randomBytes(32).toString('base64url'))"
```

将生成的密钥写入环境变量后再启动 `pig-boot`（生产环境把 `PIG_MOBILEAUTH_H5ORIGIN` 改为实际 HTTPS 域名）：

**Bash / zsh：**

```sh
export PIG_MOBILEAUTH_ENABLED=true
export PIG_MOBILEAUTH_H5ORIGIN=http://localhost:9000
export PIG_MOBILEAUTH_H5CLIENTSECRET="<替换为第 1 个密钥>"
export PIG_MOBILEAUTH_WEIXINCLIENTSECRET="<替换为第 2 个密钥>"

java -jar pig-boot/target/pig-boot.jar
```

**PowerShell：**

```powershell
$env:PIG_MOBILEAUTH_ENABLED = 'true'
$env:PIG_MOBILEAUTH_H5ORIGIN = 'http://localhost:9000'
$env:PIG_MOBILEAUTH_H5CLIENTSECRET = '<替换为第 1 个密钥>'
$env:PIG_MOBILEAUTH_WEIXINCLIENTSECRET = '<替换为第 2 个密钥>'

java -jar pig-boot/target/pig-boot.jar
```

> [!WARNING]
> `PIG_MOBILEAUTH_H5ORIGIN` 只能填写协议、主机与端口（如 `https://mobile.example.com`），不能包含路径或尾部斜杠；除 `localhost` 外必须使用 HTTPS，否则后端启动校验会直接报错。

## 3. H5 开发与发布

### 本地开发

Vite 默认将 `/admin` 代理至 `http://localhost:9999`。若后端不在本机默认端口，新建 `pig-uniapp/.env.development.local`：

```dotenv
# pig-uniapp/.env.development.local
VITE_BACKEND_URL=http://127.0.0.1:9999
```

在 `pig-uniapp` 目录启动开发服务器：

```sh
pnpm dev:h5
```

打开 `http://localhost:9000/mobile/` 即可访问。

### 构建与 Nginx 部署

```sh
pnpm build:h5
```

构建产物位于 `pig-uniapp/dist/build/h5`。将产物内容上传到服务器的 `/srv/www/mobile/` 目录，通过 HTTPS 站点同源代理 `/admin/` 至后端（保留原路径并清除外部请求携带的 `from` 请求头）：

```nginx
server {
    listen 443 ssl;
    server_name mobile.example.com;

    # 按实际路径补充 ssl_certificate 与 ssl_certificate_key
    root /srv/www;
    index index.html;

    location = /mobile {
        return 301 /mobile/;
    }

    location /mobile/ {
        try_files $uri $uri/ =404;
    }

    location /admin/ {
        proxy_pass http://127.0.0.1:9999;
        proxy_set_header Host $host;
        proxy_set_header from "";
    }
}
```

## 4. 微信小程序开发与发布

### 环境准备

1. 在管理端的**社交登录配置**中录入类型为 `MINI` 的小程序 `AppID` 与 `AppSecret`。
2. 在微信公众平台为小程序开通**手机号快速验证 / 授权**能力，并将后端 HTTPS 域名登记到 `request` 合法域名列表。
3. 确保用于测试的手机号已经绑定某个 Pig 账号。

### 配置 `.env` 文件

在 `pig-uniapp` 目录按环境新建 `.env.development.local` 或 `.env.production.local`：

```dotenv
# pig-uniapp/.env.development.local（构建生产包时使用 .env.production.local）
VITE_WX_APP_ID=wx1234567890abcdef
# 仅填 HTTPS 来源（协议 + 域名），不要追加 /admin
VITE_API_ORIGIN=https://api.example.com
```

> [!NOTE]
> [pig-uniapp/src/api/request.ts](../../pig-uniapp/src/api/request.ts) 会校验 `VITE_API_ORIGIN` 必须以 `https://` 开头且不含路径，随后自动拼接 `/admin/...`。

### 开发与构建命令

在 `pig-uniapp` 目录执行：

```sh
# 开发模式（产物位于 dist/dev/mp-weixin）
pnpm dev:mp

# 生产构建（产物位于 dist/build/mp-weixin）
pnpm build:mp
```

打开微信开发者工具，导入 `pig-uniapp/dist/dev/mp-weixin`（发版前导入 `pig-uniapp/dist/build/mp-weixin`）进行调试与上传。

## 5. 登录验收清单

两端的访问令牌有效期为 **30 分钟**，会话最长 **7 天**。上线前建议完成以下三项检查：

- [ ] **H5 登录与退出**：打开 `/mobile/` 跳转至 Pig 登录页完成登录，返回后显示当前账号；点击退出后再次访问需要重新登录。
- [ ] **小程序真机授权**：在真机触发手机号授权。已绑定 Pig 账号的手机号应成功登录；未绑定手机号应收到联系管理员的提示。
- [ ] **多端会话独立**：使用同一账号同时登录 H5 和小程序，退出其中一端后，另一端刷新仍可正常读取当前账号。

## 常用检查

在 `pig-uniapp` 目录执行：

```sh
pnpm lint
pnpm fmt:check
pnpm type-check
```

---

[← 品牌替换](rebranding.md) · [部署指南 →](deployment.md)
