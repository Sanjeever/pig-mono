# Pig 移动端

在 `pig-uniapp` 目录使用 Node.js 22.12+ 和 `package.json` 锁定的 pnpm 版本。

```sh
pnpm install --frozen-lockfile
pnpm dev:h5
pnpm dev:mp
```

H5 开发入口为 `http://localhost:9000/mobile/`。小程序开发产物位于 `dist/dev/mp-weixin`，用微信开发者工具导入。

运行 `pnpm build:h5` 和 `pnpm build:mp` 生成 `dist/build/h5` 和 `dist/build/mp-weixin`。

工程来自 [unibest 的 base 提交](https://github.com/skiyee/unibest/commit/8277fab1eccf7464d4fe63310309ad5c35cc2ce9)，保留上游 [MIT 许可证](LICENSE) 和版权声明。
