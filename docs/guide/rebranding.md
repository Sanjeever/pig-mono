# 品牌替换

开始前准备四项素材：项目名称、登录页 Logo（SVG 或透明 PNG）、折叠侧栏小图标以及浏览器 `favicon.ico`。同步替换**运行时网站配置**与**随构建打包的默认资源**，可确保首屏加载阶段与 Logo 加载失败时都展示新品牌。

## 1. 更新运行时网站配置

已有站点推荐直接在后台修改。使用具备网站配置权限的账号进入 **系统管理 → 权限管理 → 网站配置 → 品牌与展示**，更新以下参数：

| 页面字段 | 参数键（`sys_public_param`） | 展示位置 |
| --- | --- | --- |
| 网站标题 | `SITE_TITLE` | 登录页标题、展开后的侧栏名称、加载后的浏览器标签页标题 |
| 网站 Logo | `SITE_LOGO` | 管理端登录页图片（需允许未登录访问；留空时使用内置 Logo） |
| 备案 / 版权信息 | `SITE_FOOTER` | 登录页底部文字与链接 |
| 隐私提示 | `SITE_PRIVACY_TIP` | 登录页协议提示，替换为实际的服务协议与隐私政策链接 |

保存后打开登录页，确认标题、页脚与 Logo 均正常显示。后台实现见 [SysSiteConfigServiceImpl.java](../../pig-upms/pig-upms-biz/src/main/java/com/pig4cloud/pig/admin/service/impl/SysSiteConfigServiceImpl.java)。

### 让新部署的数据库默认带上品牌

在 [pig-boot/src/main/resources/db/migration](../../pig-boot/src/main/resources/db/migration/) 新增一个后续版本文件（保留已发布的 `V1__initialize_pig_mono.sql`）。在 `WHERE` 条件中同时匹配旧默认值，升级已有站点时就能保留用户手工改过的个性化文案：

```sql
-- pig-boot/src/main/resources/db/migration/V2__update_default_brand.sql
UPDATE sys_public_param
SET public_value = '你的平台名称'
WHERE public_key = 'SITE_TITLE'
  AND public_value = 'PIG ADMIN'
  AND del_flag = '0';

UPDATE sys_public_param
SET public_value = '<a href="https://beian.miit.gov.cn" target="_blank">你的备案号</a>'
WHERE public_key = 'SITE_FOOTER'
  AND public_value = '<a href="https://beian.miit.gov.cn" target="_blank">京ICP备XXXXXXXX号</a>'
  AND del_flag = '0';

UPDATE sys_public_param
SET public_value = '我已仔细阅读并接受 <a href="https://example.com/terms" target="_blank">服务协议</a>'
WHERE public_key = 'SITE_PRIVACY_TIP'
  AND public_value = '我已仔细阅读并接受 <a href="#" target="_blank">服务协议</a> 和 <a href="#" target="_blank">隐私政策</a>'
  AND del_flag = '0';
```

> [!TIP]
> - `V1` 中没有预置 `SITE_LOGO` 行，直接替换下方打包的默认 `logo.svg` 即可。
> - `sys_public_param.public_value` 在 `V1` 中定义为 `VARCHAR(128)`。如果页脚或隐私提示 HTML 更长，在同一条迁移脚本开头先扩宽字段长度。
> - 通过 SQL 直接修改数据库后，若环境沿用已有 Redis 缓存，需到网站配置页刷新缓存后再验证。

同一套发行包部署给多个客户环境时，可将默认图片打进构建产物，再由各环境在后台分别维护标题与页脚。

## 2. 替换随构建发布的默认资源

### 关键文件修改示例

**管理端首屏 HTML**（[pig-ui/index.html](../../pig-ui/index.html)）：更新 `keywords`、`description` 与 `<title>`：

```html
<meta name="keywords" content="你的平台,后台管理" />
<meta name="description" content="你的平台简介" />
<title>你的平台名称</title>
```

**站点配置加载前的兜底值**（[pig-ui/src/stores/siteConfig.ts](../../pig-ui/src/stores/siteConfig.ts)）：修改 `DEFAULT_SITE_CONFIG` 中的 `title` 与 `footer`：

```ts
const DEFAULT_SITE_CONFIG: SiteConfig = {
  // 其余字段保持不变
  title: '你的平台名称',
  footer: 'example.com',
  privacyTip: '',
  logo: '',
};
```

**OpenAPI 文档标题**（[openapi-config.yaml](../../pig-common/pig-common-swagger/src/main/resources/openapi-config.yaml)）：

```yaml
swagger:
  enabled: true
  title: 你的平台 API
  token-url: ${server.servlet.context-path:}/oauth2/token
  scope: server
```

### 完整文件清单

| 入口 | 文件路径 | 修改内容 |
| --- | --- | --- |
| 管理端首屏与图标 | [pig-ui/index.html](../../pig-ui/index.html)、[favicon.ico](../../pig-ui/public/favicon.ico) | 替换标题、元信息与浏览器标签页图标 |
| 前端初始配置 | [siteConfig.ts](../../pig-ui/src/stores/siteConfig.ts) | 更新 `DEFAULT_SITE_CONFIG` 中的默认标题和页脚 |
| 登录页默认 Logo | [logo.svg](../../pig-ui/src/assets/login/logo.svg) | 未配置 `SITE_LOGO` 或图片加载失败时展示 |
| 折叠侧栏小图标 | [logo-mini.svg](../../pig-ui/src/assets/logo-mini.svg) | 侧栏折叠后展示（展开时显示 `SITE_TITLE` 文字） |
| 首页公告 | [notice/index.vue](../../pig-ui/src/views/home/notice/index.vue) | 核对公告中的上游链接，改为自有入口或移除 |
| OAuth 登录与授权页 | [base.ftl](../../pig-auth/src/main/resources/templates/ftl/layout/base.ftl)、[confirm.ftl](../../pig-auth/src/main/resources/templates/ftl/confirm.ftl) | 更新后端渲染页的标题与品牌链接（H5 登录也会经过此页面） |
| 接口文档与启动 Banner | [openapi-config.yaml](../../pig-common/pig-common-swagger/src/main/resources/openapi-config.yaml)、[banner.txt](../../pig-common/pig-common-core/src/main/resources/banner.txt) | 交付包含接口文档或部署日志时同步更换名称 |

## 3. 替换移动端品牌（按需）

启用 `pig-uniapp` 时同步修改以下四处（构建与鉴权见[移动端](mobile.md)）：

```ts
// pig-uniapp/manifest.config.ts
export default defineManifestConfig({
  name: '你的移动端名称',
  // 其余配置保持不变
});
```

```ts
// pig-uniapp/pages.config.ts
export default defineUniPages({
  globalStyle: {
    navigationBarTitleText: '你的移动端名称',
    // 其余配置保持不变
  },
});
```

- [pig-uniapp/index.html](../../pig-uniapp/index.html)：将 `<title>Pig 移动端</title>` 改为新名称。
- [pig-uniapp/src/pages/index/index.vue](../../pig-uniapp/src/pages/index/index.vue)：将 H5 登录按钮文案 `使用 Pig 账号登录` 替换为新品牌文案。
- 微信公众平台后台：同步核对小程序名称、简称与图标，并在真机确认展示效果。

## 4. 避免顺手修改技术标识

> [!WARNING]
> 品牌替换沿用原有 Java 包名、接口前缀和数据库结构即可。若交付明确要求更改 Maven 坐标、OAuth 客户端 ID、数据库名或自定义请求头 / 会话键，请单独安排兼容迁移。例如 `X-Pig-H5` 请求头由 [pig-uniapp/src/api/request.ts](../../pig-uniapp/src/api/request.ts) 发送、[MobileH5SessionTokenResolver.java](../../pig-auth/src/main/java/com/pig4cloud/pig/auth/mobile/MobileH5SessionTokenResolver.java) 读取，两端版本必须同步切换。

## 5. 构建与验收清单

按[部署指南](deployment.md)重新构建后，使用无痕窗口逐项检查：

- [ ] **首屏与登录页**：标签页标题、favicon、登录 Logo、页脚与协议链接均已替换为新品牌。
- [ ] **Logo 兜底**：在测试环境临时填入无法访问的 `SITE_LOGO` 地址，刷新确认回退到新 `logo.svg`，随后恢复原值。
- [ ] **登录后与授权页**：侧栏展开与折叠状态显示正确；使用 OAuth 或 H5 登录的环境完整走一遍后端授权页；小程序在真机核对导航栏与账号页。
- [ ] **空库与升级库**：空库首次部署显示新默认品牌；含自定义配置的测试库升级后保留原有自定义值。
- [ ] **许可证与归属声明**：对外分发保留仓库 [LICENSE](../../LICENSE)、[NOTICE](../../NOTICE)（`pig-ui` 构建会自动复制发行声明并生成 `THIRD-PARTY-LICENSES.md`，后端打包自动打入 `META-INF/`）；交付移动端保留 [pig-uniapp/LICENSE](../../pig-uniapp/LICENSE)。

---

[← 开发约定](conventions.md) · [移动端 →](mobile.md)
