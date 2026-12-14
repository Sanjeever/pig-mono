# 仓库开发指南

## 项目结构

根 `pom.xml` 聚合 Java 17 Maven 模块。唯一 Spring Boot 入口是 `pig-boot` 下的 `PigBootApplication`，默认通过 `9999` 端口和 `/admin` 提供服务。

- `pig-auth` 负责 OAuth2、登录和令牌。 `pig-upms/pig-upms-api` 保存共享类型和进程内接口，`pig-upms/pig-upms-biz` 实现用户、权限及其他系统管理功能。
- `pig-common` 保存公共代码。 `pig-visual/pig-codegen` 和 `pig-visual/pig-quartz` 分别负责代码生成和调度。
- `pig-ui` 是 Vue 管理端，`pig-uniapp` 提供 H5 和微信小程序入口。`pig-boot/src/main/resources/db/migration/` 保存 Flyway 迁移。MySQL 与 Redis 独立运行。

跨模块调用使用 Spring Bean 或已有应用事件。共享接口放在 API 模块，避免业务实现模块互相依赖。保持现有 REST 路径、OAuth2 协议、权限和存量数据格式。开源版范围沿用上游，包括用户权限、消息、文件、代码生成和定时任务。

## 构建和验证

在 `pig-ui` 使用 Node.js 22.12+ 和项目锁定的 pnpm 版本，运行 `pnpm install --frozen-lockfile` 和 `pnpm build`。开发时用 `pnpm dev`，Vite 将 `/admin/**` 代理至 `pig-boot`。

在根目录运行 `mvn -B -ntp -DskipTests=false clean verify`。交付物为 `pig-boot/target/pig-boot.jar` 和 `pig-ui/dist`。运行同一个 JAR 可启用内嵌页面，或关闭内嵌映射后由独立站点发布前端。运行配置与代理示例见[部署指南](docs/guide/deployment.md)。

Java 源码每级缩进使用四个空格。`mvn spring-javaformat:apply` 会格式化源码，`mvn spring-javaformat:validate` 会检查格式。

按改动运行最小有效验证。缺陷修复用失败测试复现后验证修复，新增校验覆盖无效输入。沿用 `spring-boot-starter-test` 中的 JUnit 5、AssertJ 和 Mockito。测试类以 `Tests.java` 结尾，测试数据放在对应模块的 `src/test/resources`。交付前用同一套产物验证两种部署。

## Java 开发约定

- 禁止声明 `record`。数据类优先使用顶层 Java POJO 和 Lombok。迁移时保留不可变性、构造校验及现有序列化字段。
- 禁止声明嵌套类型，包括静态成员类、内部类、局部类、匿名类、嵌套接口、枚举和注解。将类型定义移到同包独立文件，优先使用包级可见性。可引用第三方库的嵌套类型。
- 禁止使用 `var` 声明局部变量、资源或 Lambda 参数。需要声明类型时写出具体类型。普通 Lambda 参数可沿用类型推断。
- Checkstyle 覆盖手写生产和测试 Java 源码。根目录运行 `mvn -B -ntp validate` 即可检查，CI 的 Maven 构建会自动执行。
- MyBatis 自定义 SQL 写在同模块的 `src/main/resources/mapper/` 下，XML 文件与 Mapper 接口同名。XML 的 `namespace` 填接口全限定名，语句 `id` 与方法名一致。Java 接口保留方法签名及 `@Mapper`、`@Param` 等声明。禁止使用 `@Select`、`@Insert`、`@Update`、`@Delete` 及其 `Provider` 变体或 `@SelectKey` 承载 SQL。字段名和别名使用小写 `snake_case`。
- 数据库变更在 `pig-boot/src/main/resources/db/migration/` 新增 `V<版本>__<变更名>.sql`，版本号在仓库内唯一。已发布脚本保持原样，修正通过新版本提交。

## 前端开发约定

以下路径以 `pig-ui/` 为基准。源码位于 `src/`，使用 `/@/` 别名导入。功能页面以 `views/<功能>/index.vue` 为入口，共享组件放在 `components/`，布局放在 `layout/`。静态资源放在 `public/`，SVG 图标放在 `src/assets/icons/`，由 Vite 的 `svgBuilder` 处理。

- **接口和鉴权**。在 `src/api/` 封装 `/admin/**` 请求，在 `src/types/` 定义请求与响应类型。调用方使用 `await`，按业务需要处理错误。复用 `/@/utils/request.ts` 注入鉴权头、处理报文加密和令牌失效响应。
- **路由和状态**。`src/router/backEnd.ts` 按后端菜单与权限加载动态路由，`src/router/route.ts` 定义静态路由，`src/router/index.ts` 管理导航守卫并为 KeepAlive 将路由压平至两级。为需要缓存的页面保留匹配的组件名称。用户、路由、标签页、主题和字典等状态放在 `src/stores/`，按需配置 Pinia 持久化。
- **组件和样式**。使用 Vue 3 Composition API 和 `<script setup>`，共享组件采用 `PascalCase.vue` 命名。TypeScript 优先使用明确的类型。沿用 Element Plus 表单校验、Tailwind CSS 响应式样式和 `src/theme/` 的主题变量。中英文文案通过 `src/i18n/` 维护。
- **检查和测试**。`pnpm lint` 用 Oxlint 检查 JavaScript、TypeScript 和 Vue 组件中的脚本，`pnpm fmt:check` 用 Oxfmt 检查格式。使用两个空格缩进、单引号、语句末尾分号和 150 字符行宽。`pnpm lint:fix` 和 `pnpm fmt` 会改写文件，处理后核对 diff。前端改动按需验证 `pnpm build` 和浏览器交互。需要引入自动化测试时，单元测试优先采用 Vitest，端到端测试可用 Playwright 或 Cypress。`*.spec.ts` 与被测代码同目录，覆盖率目标为 80% 及以上。

开发站点默认端口为 `8888`，可通过 `VITE_PORT` 修改。使用 `.env.development.local` 覆盖本地配置。代理地址由 `VITE_BACKEND_URL` 指定，灰度请求头由 `VITE_GRAY_VERSION` 配置。

## 移动端开发约定

- 开发 `pig-uniapp` 页面前，使用项目级 [uview-pro 技能](.agents/skills/uview-pro/SKILL.md)，先查对应组件的 API 卡片。与安装版本有差异时，以项目实装源码为准。
- 优先复用 uView Pro 的组件、[工具函数](https://uviewpro.cn/zh/tools/intro.html)和组合式函数，避免重复实现或引入同类依赖。`u-*` 组件通过 `pages.config.ts` 的 `easycom` 自动引入，工具函数优先使用 `import { $u } from 'uview-pro'`。
- 布局使用 uni-app 基础组件和 UnoCSS，颜色使用 uView Pro 主题变量。H5 保留原生链接和按钮的键盘操作语义。
- 接口请求统一通过 `src/api/request.ts` 发起，保留 H5 与微信小程序各自的鉴权和令牌处理逻辑。
- 在 `pig-uniapp` 运行 `pnpm lint`（含官方组件用法校验）、`pnpm fmt:check` 和 `pnpm type-check`。组件改动还需运行 `pnpm build:h5` 和 `pnpm build:mp`。

## 改动和提交

- 编码前核对需求、调用关系和验收标准。重大歧义先澄清，优先选择能满足需求的简单做法。
- 保持改动聚焦。每一处改动应能对应需求，复用已有实现，避免顺手重构和无关格式化。
- 按路径暂存，按逻辑阶段提交。使用中文 Conventional Commits，例如 `fix(upms): 清理登录失败缓存`。本地交接文件 `handoff.md` 留在工作区。
- PR 说明影响模块、验证和需要关注的数据库或配置变化，关联对应问题。UI 或 API 响应发生变化时提供截图或请求示例。
- 环境凭据通过运行配置提供。保持种子数据可公开，避免提交本地环境文件、依赖目录和构建产物。
- 保留 [Apache 2.0 许可证](LICENSE)、上游版权、作者与 [归属声明](NOTICE)，随发行物保留适用的第三方许可证。
