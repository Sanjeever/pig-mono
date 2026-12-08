# PIG 管理端

Vue 3 管理端沿用 PIG UI 4.2.0，使用 Vite、Element Plus 和 Hash 路由。

使用 Node.js 22.12+ 和 `package.json` 锁定的 pnpm 版本。

```sh
pnpm install --frozen-lockfile
pnpm dev
```

开发站点默认运行在 `http://localhost:8888`，通过 `/admin/**` 代理至 `pig-boot`。后端地址可在 `.env.development.local` 设置 `VITE_BACKEND_URL`。

`pnpm build` 生成 `dist`，供 JAR 内嵌或独立发布。构建和部署细节见 [仓库 README](../README.md)。上游源码、版权与第三方归属见 [NOTICE](../NOTICE)。
