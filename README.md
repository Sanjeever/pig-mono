# PIG 模块化单体

基于 PIG 与 PIG UI 4.2.0 的模块化单体发行版。`pig-boot` 在单个 Spring Boot 进程中运行认证、用户权限、代码生成和定时任务。管理端 `pig-ui` 可随 JAR 内嵌发布或独立部署，移动端 `pig-uniapp` 支持 H5 和微信小程序。

## 文档

[快速开始](https://sanjeever.github.io/pig-mono/guide/quick-start.html) · [本地开发](https://sanjeever.github.io/pig-mono/guide/local-development.html) · [部署指南](https://sanjeever.github.io/pig-mono/guide/deployment.html)

完整目录见 [在线文档](https://sanjeever.github.io/pig-mono/) 或 [仓库文档](docs/README.md)。

## 来源与许可证

感谢 PIG 的开源作者和维护团队。 [lltx（leng leng）](https://github.com/lltx) · [pig-mesh](https://github.com/pig-mesh)

- 项目沿用 Apache 2.0 许可证。 [LICENSE](LICENSE) · [NOTICE](NOTICE)
- 上游 4.2.0 对应提交为 [PIG 后端](https://github.com/pig-mesh/pig/tree/0d57d08ff047ee7ec2c224f6e5702c23851949c7) · [PIG UI 管理端](https://github.com/pig-mesh/pig-ui/tree/ecdb12baaf81cbcd0ff68164ee0b1adbb5434f52)
- `pig-uniapp` 基于 unibest，保留上游 MIT 许可证与版权声明。 [unibest 的 base 提交](https://github.com/skiyee/unibest/commit/8277fab1eccf7464d4fe63310309ad5c35cc2ce9) · [MIT 许可证](pig-uniapp/LICENSE)
