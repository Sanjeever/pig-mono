# PIG 模块化单体

基于 PIG 与 PIG UI 4.2.0 的模块化单体发行版。认证、用户权限、代码生成和定时任务由 `pig-boot` 在单个 Spring Boot 进程内运行；管理端 `pig-ui` 支持随 JAR 内嵌发布或由 Nginx 独立托管；移动端 `pig-uniapp` 提供 H5 与微信小程序入口。

```mermaid
flowchart LR
    UI["pig-ui 管理端<br/>开发 :8888 / 独立静态站点"] -->|/admin/**| Boot
    Mobile["pig-uniapp 移动端<br/>H5 :9000/mobile/ · 微信小程序"] -->|/admin/**| Boot
    Boot["pig-boot 单体后端 :9999/admin<br/>auth · upms · codegen · quartz · 内嵌 pig-ui"]
    Boot --> MySQL[(MySQL 8)]
    Boot --> Redis[(Redis)]
```

## 快速入口

准备好 Java 17、Maven、Node.js 22.12+（`pnpm@12.16.1`）、MySQL 8 和 Redis，创建空库 `pig_mono` 并配好连接后即可启动：

```sh
cd pig-ui && pnpm install --frozen-lockfile && pnpm build && cd ..
mvn -B -ntp -DskipTests=false clean verify
java -jar pig-boot/target/pig-boot.jar --spring.flyway.enabled=true
```

打开 `http://localhost:9999/admin/`，使用默认账号 `admin` / `123456` 登录。详细步骤与热更新联调见[快速开始](docs/guide/quick-start.md)。

## 文档导航

在线阅读请访问 [VitePress 文档站](https://sanjeever.github.io/pig-mono/)。仓库内也可查看[文档总览](docs/README.md)。

本地预览时，在 `docs/` 下运行 `pnpm install --frozen-lockfile` 和 `pnpm dev`。

### 入门

- [快速开始](docs/guide/quick-start.md) — 准备环境、建库、打包并首次登录管理端
- [本地开发](docs/guide/local-development.md) — 模块职责、前后端热更新联调与检查命令

### 开发指南

- [二次开发（上）：后端模块](docs/guide/backend-module.md) — 新增业务模块、Flyway 建表与权限接口
- [二次开发（下）：前端页面与权限](docs/guide/frontend-page.md) — 封装 API、编写页面、配置菜单并验收
- [开发约定](docs/guide/conventions.md) — Java Checkstyle 规则、MyBatis XML 与前端规范示例
- [品牌替换](docs/guide/rebranding.md) — 替换网站配置、幂等迁移默认值与构建资源
- [移动端](docs/guide/mobile.md) — H5 与微信小程序的开发、登录配置和发布验收

### 运维与速查

- [部署指南](docs/guide/deployment.md) — 生产配置模板、Flyway 迁移、内嵌部署与独立部署
- [配置速查](docs/reference/configuration.md) — 后端配置项、环境变量与前后端联动键名
- [常见问题](docs/reference/troubleshooting.md) — 启动迁移、构建联调、权限与品牌排查

## 来源与许可证

感谢 [lltx（leng leng）](https://github.com/lltx) 和 [pig-mesh 团队](https://github.com/pig-mesh) 开源并持续维护 PIG。

- 本仓库沿用 Apache 2.0 许可证，上游 4.2.0 对应提交见 [PIG 后端](https://github.com/pig-mesh/pig/tree/0d57d08ff047ee7ec2c224f6e5702c23851949c7) 和 [PIG UI 管理端](https://github.com/pig-mesh/pig-ui/tree/ecdb12baaf81cbcd0ff68164ee0b1adbb5434f52)。
- `pig-uniapp` 基于 [unibest 的 base 提交](https://github.com/skiyee/unibest/commit/8277fab1eccf7464d4fe63310309ad5c35cc2ce9)，保留上游 [MIT 许可证](pig-uniapp/LICENSE) 与版权声明。
- 完整授权与版权归属见 [LICENSE](LICENSE) 和 [NOTICE](NOTICE)。
