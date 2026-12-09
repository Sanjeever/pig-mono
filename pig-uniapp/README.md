# Pig 移动端

在 `pig-uniapp` 目录使用 Node.js 22.12+ 和 `package.json` 锁定的 pnpm 版本。

```sh
pnpm install --frozen-lockfile
pnpm dev:h5
pnpm dev:mp
```

H5 开发入口为 `http://localhost:9000/mobile/`。小程序开发产物位于 `dist/dev/mp-weixin`，用微信开发者工具导入。

运行 `pnpm build:h5` 和 `pnpm build:mp` 生成 `dist/build/h5` 和 `dist/build/mp-weixin`。

## 启用移动端登录

在 `pig-boot` 的运行环境设置以下变量。两个 OAuth 客户端密钥分别生成，使用至少 32 个 Base64URL 字符。

| 变量 | 用途 |
| --- | --- |
| `PIG_MOBILEAUTH_ENABLED` | 设为 `true` 启用移动端鉴权 |
| `PIG_MOBILEAUTH_H5ORIGIN` | H5 站点来源，例如本地 `http://localhost:9000` 或生产 `https://mobile.example.com`，省略尾部斜杠 |
| `PIG_MOBILEAUTH_H5CLIENTSECRET` | H5 OAuth 客户端密钥 |
| `PIG_MOBILEAUTH_WEIXINCLIENTSECRET` | 微信小程序 OAuth 客户端密钥 |

H5 默认将 `/admin/**` 转发至 `http://localhost:9999`，可用 `.env.development.local` 中的 `VITE_BACKEND_URL` 覆盖。部署时将 `dist/build/h5` 发布到 H5 站点的 `/mobile/`，同源反向代理 `/admin/**` 至 `pig-boot`，保留请求路径并清除外部 `from` 标头。生产站点使用 HTTPS。

微信小程序通过 `.env.development.local` 或 `.env.production.local` 设置 `VITE_WX_APP_ID` 和 `VITE_API_ORIGIN`。后者为已登记的 HTTPS `request` 合法域名，省略 `/admin`。在 Pig 社交配置中配置 `MINI` 类型的 AppID 和 AppSecret，并确认该小程序已开通手机号授权能力。用于登录的手机号须已绑定 Pig 账号。

## 登录验收

- H5 使用 Pig 登录页登录，回到 `/mobile/` 读到当前账号。退出后重新访问页面，需要重新登录。
- 用微信开发者工具导入小程序产物，并用真机完成手机号授权。验证已绑定账号可以登录，未绑定账号提示联系管理员。
- 使用同一账号同时登录两端，检查任一端退出后另一端仍可读取当前账号。访问令牌有效期为 30 分钟，会话最长 7 天。

## 来源和许可证

工程来自 [unibest 的 base 提交](https://github.com/skiyee/unibest/commit/8277fab1eccf7464d4fe63310309ad5c35cc2ce9)，保留上游 [MIT 许可证](LICENSE) 和版权声明。
