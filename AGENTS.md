# 仓库开发指南

## 项目结构

根 `pom.xml` 聚合 Java 17 Maven 模块。唯一 Spring Boot 入口是 `pig-boot` 下的 `PigBootApplication`，默认通过 `9999` 端口和 `/admin` 提供服务。

- `pig-auth` 负责 OAuth2、登录和令牌。 `pig-upms/pig-upms-api` 保存共享类型和进程内接口，`pig-upms/pig-upms-biz` 实现用户、权限及其他系统管理功能。
- `pig-common` 保存公共代码。 `pig-visual/pig-codegen` 和 `pig-visual/pig-quartz` 分别负责代码生成和调度。
- `pig-ui` 是 Vue 管理端。 `db/pig.sql` 包含业务表、种子数据和 Quartz 表。MySQL 与 Redis 独立运行。

跨模块调用使用 Spring Bean 或已有应用事件。共享接口放在 API 模块，避免业务实现模块互相依赖。保持现有 REST 路径、OAuth2 协议、权限和存量数据格式。开源版范围沿用上游，包括用户权限、消息、文件、代码生成和定时任务。

## 构建和验证

在 `pig-ui` 使用 Node.js 22.12+ 和项目锁定的 pnpm 版本，运行 `pnpm install --frozen-lockfile` 和 `pnpm build`。开发时用 `pnpm dev`，Vite 将 `/admin/**` 代理至 `pig-boot`。

在根目录运行 `mvn -B -ntp -DskipTests=false clean verify`。交付物为 `pig-boot/target/pig-boot.jar` 和 `pig-ui/dist`。运行同一个 JAR 可启用内嵌页面，或关闭内嵌映射后由独立站点发布前端。运行配置与代理示例见 [README.md](README.md)。

按改动运行最小有效验证。缺陷修复用失败测试复现后验证修复，新增校验覆盖无效输入。沿用 `spring-boot-starter-test` 中的 JUnit 5、AssertJ 和 Mockito。测试类以 `Tests.java` 结尾，测试数据放在对应模块的 `src/test/resources`。交付前用同一套产物验证两种部署。

## 改动和提交

- 编码前核对需求、调用关系和验收标准。重大歧义先澄清，优先选择能满足需求的简单做法。
- 保持改动聚焦。每一处改动应能对应需求，复用已有实现，避免顺手重构和无关格式化。
- 按路径暂存，按逻辑阶段提交。使用中文 Conventional Commits，例如 `fix(upms): 清理登录失败缓存`。本地交接文件 `handoff.md` 留在工作区。
- PR 说明影响模块、验证和需要关注的数据库或配置变化。UI 或 API 响应发生变化时提供截图或请求示例。
- 环境凭据通过运行配置提供。保持种子数据可公开，避免提交本地环境文件、依赖目录和构建产物。
- 保留 [Apache 2.0 许可证](LICENSE)、上游版权、作者与 [归属声明](NOTICE)，随发行物保留适用的第三方许可证。
