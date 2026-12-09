# PIG 模块化单体

本项目基于 PIG 和 PIG UI 4.2.0。认证、用户权限、代码生成和定时任务等后端模块由 `pig-boot` 在一个 Spring Boot 进程中启动。Vue 管理端 `pig-ui` 支持随 JAR 内嵌部署或独立发布，`pig-uniapp` 提供 H5 和微信小程序入口。

## 文档

- [快速开始](docs/quick-start.md) · 初始化本地环境、构建并登录管理端
- [本地开发](docs/development.md) · 模块结构、前后端联调和检查命令
- [部署指南](docs/deployment.md) · 生产配置、内嵌部署和独立部署
- [移动端](docs/mobile.md) · H5 和微信小程序的开发、部署和登录验收

上游参考资料见[文档索引](docs/README.md)。

## 来源和许可证

感谢 [lltx（leng leng）](https://github.com/lltx) 和 [pig-mesh 团队](https://github.com/pig-mesh) 将 PIG 开源并持续维护。

- 本仓库沿用 Apache 2.0 许可证。上游 4.2.0 对应提交见 [PIG 后端](https://github.com/pig-mesh/pig/tree/0d57d08ff047ee7ec2c224f6e5702c23851949c7)和 [PIG UI 管理端](https://github.com/pig-mesh/pig-ui/tree/ecdb12baaf81cbcd0ff68164ee0b1adbb5434f52)。
- `pig-uniapp` 基于 [unibest 的 base 提交](https://github.com/skiyee/unibest/commit/8277fab1eccf7464d4fe63310309ad5c35cc2ce9)，保留上游 [MIT 许可证](pig-uniapp/LICENSE)和版权声明。
- 授权和版权信息见[许可证](LICENSE)和[归属声明](NOTICE)。
