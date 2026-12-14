# 文档总览

欢迎阅读 PIG 模块化单体文档。你可以按下方顺序从零跑通项目，或直接跳转到对应场景。

## 推荐阅读路线

```mermaid
flowchart LR
    A[快速开始] --> B[本地开发]
    B --> C[后端模块]
    C --> D[前端页面与权限]
    D --> E[部署指南]
```

### 入门

| 文档 | 内容 |
| --- | --- |
| [快速开始](guide/quick-start.md) | 准备依赖、初始化 MySQL 空库、构建内嵌产物并首次登录管理端。 |
| [本地开发](guide/local-development.md) | 查看模块入口、启动双端热更新、编写 Flyway 迁移并运行检查。 |

### 开发指南

| 文档 | 内容 |
| --- | --- |
| [二次开发（上）：后端模块](guide/backend-module.md) | 以资产台账为例新建 Maven 模块、建表、实现分页与新增接口。 |
| [二次开发（下）：前端页面与权限](guide/frontend-page.md) | 接入请求封装、分页表格与弹窗表单，配置菜单按钮权限并验收。 |
| [开发约定](guide/conventions.md) | 从 [AGENTS.md](../AGENTS.md) 提炼的 Java、MyBatis、Vue 与移动端编码约定及示例。 |
| [品牌替换](guide/rebranding.md) | 更换后台站点配置、幂等迁移 SQL、前端与授权页默认品牌及移动端名称。 |
| [移动端](guide/mobile.md) | 开发、构建和部署 H5 与微信小程序，配置鉴权变量并验收登录。 |

### 运维与速查

| 文档 | 内容 |
| --- | --- |
| [部署指南](guide/deployment.md) | 复制生产配置模板、使用 Flyway CLI 迁移数据库，选择内嵌或独立部署。 |
| [配置速查](reference/configuration.md) | 汇总后端 YAML、环境变量、`pig-ui` 与 `pig-uniapp` 的 `.env` 键名及联动关系。 |
| [常见问题](reference/troubleshooting.md) | 按现象快速定位启动迁移、联调构建、权限校验与移动端配置故障。 |

## 核心技术栈与默认端口

| 组成部分 | 目录 | 技术栈 | 默认端口 / 路径 |
| --- | --- | --- | --- |
| 单体后端 | [pig-boot](../pig-boot/) | Java 17、Spring Boot 4.2、MyBatis-Plus 3.5、Flyway | `9999`，前缀 `/admin` |
| 管理端 | [pig-ui](../pig-ui/) | Vue 3、TypeScript、Element Plus、Vite | 开发 `8888`，内嵌 `/admin/` |
| 移动端 | [pig-uniapp](../pig-uniapp/) | uni-app、Vue 3、uView Pro、UnoCSS | H5 `9000`，路径 `/mobile/` |

## 上游参考资料

- [上游 PIG README](https://github.com/pig-mesh/pig/blob/master/README.md) 介绍上游支持的整体能力与模块划分。
- [上游 PIG 技术指南](https://docs.pig4cloud.com/open) 首页标注为开源 v3，可参考通用业务功能。

> [!TIP]
> 本仓库的启动方式、Flyway 迁移、构建命令与部署配置与上游微服务版不同，实际操作均以本目录文档为准。

---

下一步：[快速开始 →](guide/quick-start.md)
