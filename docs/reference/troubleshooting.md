# 常见问题

按使用阶段列出高频故障的定位与处理方式。

## 启动与数据库迁移

### 应用启动成功，但数据库里没有表

- **原因**：仓库默认在 [application.yml](../../pig-boot/src/main/resources/application.yml) 中关闭了 Flyway（`spring.flyway.enabled: false`），直接运行 `PigBootApplication` 或 `java -jar` 不会执行建表脚本。
- **解决**：本地首次启动或新增迁移脚本后显式传入开关：

  ```sh
  java -jar pig-boot/target/pig-boot.jar --spring.flyway.enabled=true
  ```

  在 IDE 中运行时，将该参数填到启动配置的 **Program arguments**。生产环境请改用 [Flyway CLI](../guide/deployment.md#4-迁移数据库)。

### Flyway 报 checksum mismatch（校验和不匹配）

- **原因**：修改了已经执行过并写入 `flyway_schema_history` 的 SQL 文件。
- **解决**：恢复已发布迁移文件的原始内容，将表结构或数据修正放到下一个递增版本文件（例如 `V3__fix_asset_ledger.sql`）。若是本地尚未共享的全新测试库，也可删库重建后重新迁移。

### `mvn clean verify` 报缺少 `pig-ui/dist/index.html`

- **原因**：`pig-boot` 在 `prepare-package` 阶段会把 `pig-ui/dist` 同步进 JAR，尚未执行前端构建会直接终止打包。
- **解决**：先构建管理端再执行 Maven：

  ```sh
  cd pig-ui && pnpm install --frozen-lockfile && pnpm build && cd ..
  mvn -B -ntp -DskipTests=false clean verify
  ```

### `mvn validate` 报 Checkstyle 或格式错误

- **原因**：触发了 `spring-javaformat` 格式差异，或代码中使用了仓库禁止的 `record`、嵌套/匿名类、`var` 以及注解 SQL（`@Select` 等）。
- **解决**：格式问题先运行自动修复，语法约束对照[开发约定](../guide/conventions.md#java-编码规则)调整：

  ```sh
  mvn -B -ntp spring-javaformat:apply
  mvn -B -ntp validate
  ```

## 本地联调与部署

### `pnpm build` 提示 JavaScript heap out of memory

- **原因**：管理端打包内存开销较高，[pig-ui/package.json](../../pig-ui/package.json) 默认通过 `NODE_OPTIONS=--max-old-space-size=8192` 申请 8 GB 堆内存；若机器可用内存不足或环境变量被覆盖可能溢出。
- **解决**：关闭占用大内存的无关进程后重试；在内存更大的构建机上执行发版打包。

### 登录时提示密码错误或报文解密失败

- **原因**：后端 `security.encode-key` 与构建 `pig-ui` 时的 `VITE_PWD_ENC_KEY` 不一致，或修改数据库 OAuth2 客户端密钥后未同步更新 `VITE_OAUTH2_*_CLIENT` 并重新构建前端。
- **解决**：核对两侧配置保持一致（见[配置速查 · 跨端联动配置](configuration.md#跨端联动配置)），修改 `pig-ui/.env*` 后重新执行 `pnpm build`。

### 独立部署时接口全部 404

- **原因**：Nginx `location /admin/` 中的 `proxy_pass` 末尾误加了斜杠（`http://127.0.0.1:9999/`），导致转发时丢失 `/admin` 前缀。
- **解决**：去掉 `proxy_pass` 末尾斜杠并同时保留 `from` 头清理：

  ```nginx
  location /admin/ {
      proxy_pass http://127.0.0.1:9999;
      proxy_set_header Host $host;
      proxy_set_header from "";
  }
  ```

## 二次开发与权限

### 刚分配了菜单和权限，页面仍看不到或接口被拒绝

- **原因**：角色权限变更不会刷新已登录会话的缓存菜单与令牌权限。
- **解决**：退出对应测试账号后重新登录。

### 侧栏缺少新增菜单

- **原因**：菜单尚未授予当前账号所属角色，或 `sys_menu.parent_id` 指向了不存在 / 隐藏的父节点，或 `visible` 为 `'0'`。
- **解决**：在数据库核对菜单行：

  ```sql
  SELECT menu_id, name, parent_id, path, menu_type, visible, del_flag
  FROM sys_menu
  WHERE menu_id = 86000;
  ```

  然后在 **系统管理 → 权限管理 → 角色管理** 确认该菜单及其父目录均已勾选，并重新登录。

### 菜单可见，点击后页面空白或 404

- **原因**：`sys_menu.path` 与 `pig-ui/src/views/` 下的文件路径不匹配。
- **解决**：确认文件位于 `pig-ui/src/views<path>.vue`（例如 `path = '/assets/ledger/index'` 对应 `pig-ui/src/views/assets/ledger/index.vue`）。若路由地址与组件路径需要分离，单独填写 `sys_menu.component`。

### 页面能打开，但列表或提交接口返回拒绝访问

- **原因**：按钮权限项（`menu_type = '1'`）未分配给当前角色，或 `sys_menu.permission` 与 Controller 的 `@HasPermission(...)` 字符串拼写不一致。
- **解决**：核对三处标识完全一致：`sys_menu.permission`、Vue 模板 `v-auth="'...'"`、Controller `@HasPermission("...")`，重新授权并登录。

### 自定义 Mapper XML 报 `Invalid bound statement (not found)`

- **原因**：XML 放进了 `mapper/` 的二级子目录，或文件名不以 `Mapper.xml` 结尾，或 `namespace` / `id` 与接口方法不匹配。
- **解决**：将文件直接放在 `src/main/resources/mapper/<接口名>.xml`（匹配 `classpath*:/mapper/*Mapper.xml`），核对 `namespace` 为接口全限定名且 `id` 与方法名一致。

## 品牌替换与移动端

### 直接执行 SQL 更新 `SITE_TITLE` 后，登录页标题没有变化

- **原因**：站点聚合配置由 Redis 缓存（见 [SysSiteConfigServiceImpl.java](../../pig-upms/pig-upms-biz/src/main/java/com/pig4cloud/pig/admin/service/impl/SysSiteConfigServiceImpl.java)），直接改表不会触发缓存失效。
- **解决**：登录后台进入 **系统管理 → 权限管理 → 网站配置** 刷新缓存，再使用无痕窗口验证。

### 开启移动端鉴权后后端启动失败

- **原因**：[MobileAuthProperties.java](../../pig-auth/src/main/java/com/pig4cloud/pig/auth/mobile/MobileAuthProperties.java) 在启动时严格校验四项配置。常见错误包括 `PIG_MOBILEAUTH_H5ORIGIN` 带了 `/mobile/` 或尾部斜杠、非 `localhost` 使用了 `http://`、密钥短于 32 位 Base64URL 字符，或 H5 与小程序使用了相同密钥。
- **解决**：重新生成两个不同密钥并去掉 `PIG_MOBILEAUTH_H5ORIGIN` 末尾路径与斜杠，完整示例见[移动端 · 配置后端移动端鉴权](../guide/mobile.md#2-配置后端移动端鉴权)。

### 微信小程序报错“未配置小程序 HTTPS 接口地址”

- **原因**：未设置 `VITE_API_ORIGIN`，或值不是合法的 `https://<host>` 来源（例如使用了 `http://` 或拼接了 `/admin`）。
- **解决**：在 `pig-uniapp/.env.development.local`（或 `.env.production.local`）中填写纯 HTTPS 来源后重新编译小程序：

  ```dotenv
  VITE_API_ORIGIN=https://api.example.com
  ```

---

[← 配置速查](configuration.md) · [文档总览 ↑](../README.md)
