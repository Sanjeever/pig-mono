# 移动端

[pig-uniapp](../pig-uniapp/) 提供 H5 和微信小程序入口，两端使用现有 Pig 账号与权限。后端环境的准备过程见[快速开始](quick-start.md)。

## 开发与构建

使用 Node.js 22.12+ 和 [pig-uniapp/package.json](../pig-uniapp/package.json) 锁定的 pnpm 版本。从仓库根目录安装依赖。

```sh
cd pig-uniapp
pnpm install --frozen-lockfile
```

下表中的命令和产物路径均相对于 `pig-uniapp` 目录。

| 平台 | 开发命令与入口 | 构建命令与产物 |
| --- | --- | --- |
| H5 | `pnpm dev:h5`，打开 [http://localhost:9000/mobile/](http://localhost:9000/mobile/) | `pnpm build:h5`，产物位于 `dist/build/h5` |
| 微信小程序 | `pnpm dev:mp`，用微信开发者工具导入 `dist/dev/mp-weixin` | `pnpm build:mp`，产物位于 `dist/build/mp-weixin` |

## 登录配置

在 `pig-boot` 的运行环境设置以下变量，再启动后端。两个 OAuth 客户端密钥须各自使用至少 32 个 Base64URL 字符，且值不同。

| 变量 | 用途 |
| --- | --- |
| `PIG_MOBILEAUTH_ENABLED` | 设为 `true` 启用移动端鉴权。 |
| `PIG_MOBILEAUTH_H5ORIGIN` | H5 站点来源，例如开发时填 `http://localhost:9000`，部署时填 `https://mobile.example.com`。省略路径和尾部斜杠。 |
| `PIG_MOBILEAUTH_H5CLIENTSECRET` | H5 OAuth 客户端密钥。 |
| `PIG_MOBILEAUTH_WEIXINCLIENTSECRET` | 微信小程序 OAuth 客户端密钥。 |

### H5

开发服务器默认将 `/admin/**` 代理至 `http://localhost:9999`。可在 `pig-uniapp/.env.development.local` 中用 `VITE_BACKEND_URL` 修改代理目标。

生产环境将 `pig-uniapp/dist/build/h5` 发布到 HTTPS 站点的 `/mobile/`。同源代理 `/admin/**` 至 `pig-boot`，保留原路径并清除外部请求携带的 `from` 请求头。代理配置可参考[部署指南](deployment.md)。

### 微信小程序

在 `pig-uniapp/.env.development.local` 或 `pig-uniapp/.env.production.local` 中设置 `VITE_WX_APP_ID` 和 `VITE_API_ORIGIN`。后者填写已在微信小程序后台登记为 `request` 合法域名的 HTTPS 来源，省略 `/admin`。

在 Pig 的社交配置中填写 `MINI` 类型的 AppID 和 AppSecret，并为小程序开通手机号授权能力。用于登录的手机号须已绑定 Pig 账号。

## 登录验收

- 在 H5 通过 Pig 登录页登录。返回 `/mobile/` 后应显示当前账号，退出后再次访问需要重新登录。
- 用微信开发者工具导入小程序产物，在真机上完成手机号授权。已绑定手机号应能登录，未绑定手机号应收到联系管理员的提示。
- 使用同一账号登录 H5 和小程序。任一端退出后，另一端仍可读取当前账号。访问令牌有效期为 30 分钟，会话最长 7 天。
