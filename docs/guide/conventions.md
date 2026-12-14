# 开发约定

本页汇总日常编码最容易触发构建失败的仓库规则，内容提炼自 [AGENTS.md](../../AGENTS.md) 与根 [pom.xml](../../pom.xml)。

## Java 编码规则

执行 `mvn -B -ntp validate` 时，Maven 会同时运行 `spring-javaformat:validate` 和 Checkstyle（覆盖生产源码与测试源码）。以下四类写法会直接阻断构建：

### 1. 禁止声明 `record`

使用顶层 Java POJO 和 Lombok 注解代替，保留校验注解与既有序列化字段：

```java
// 错误
public record AssetDTO(String assetCode, String assetName) {
}

// 正确（独立文件 AssetDTO.java）
@Data
public class AssetDTO {

    private String assetCode;

    private String assetName;

}
```

### 2. 禁止嵌套类型与匿名类

包括静态成员类、内部类、局部类、匿名类、嵌套接口、枚举和注解。将类型拆到同包独立文件，优先使用包级可见性；可以引用第三方库已有的嵌套类型。

```java
// 错误
public class AssetService {

    static class AssetRow {
        String code;
    }

}

// 正确（同包独立文件 AssetRow.java）
class AssetRow {

    private String code;

}
```

### 3. 禁止使用 `var`

局部变量、try-with-resources 资源和显式类型 Lambda 参数都写出具体类型（普通 Lambda 参数可继续省略类型）：

```java
// 错误
var names = new ArrayList<String>();

// 正确
List<String> names = new ArrayList<>();
items.stream().map(item -> item.getAssetName()).toList();
```

### 4. 自定义 SQL 必须写在 Mapper XML 中

禁止在 Mapper 接口使用 `@Select`、`@Insert`、`@Update`、`@Delete`、对应 `*Provider` 或 `@SelectKey`。

- Java 接口放在模块 `mapper` 包下，声明 `@Mapper` 和 `@Param`。
- XML 放在同模块 `src/main/resources/mapper/<接口名>.xml`（单层目录，匹配 `classpath*:/mapper/*Mapper.xml`）。
- XML 的 `namespace` 填 Mapper 全限定名，语句 `id` 与方法名一致。
- SQL 中的列名和别名全部使用小写下划线 `snake_case`，避免驼峰命名。

### 格式与测试约定

- 缩进使用 4 个空格，提交前运行 `mvn -B -ntp spring-javaformat:apply` 统一排版。
- 单元测试沿用 JUnit 5、AssertJ 与 Mockito，测试类以 `Tests.java` 结尾，测试夹具放在对应模块的 `src/test/resources`。
- 跨模块调用使用 Spring Bean 或应用事件；共享接口放在 `*-api` 模块，避免业务实现模块相互依赖。

## 数据库变更规则

- 变更脚本放在 [pig-boot/src/main/resources/db/migration](../../pig-boot/src/main/resources/db/migration/)，格式为 `V<唯一版本号>__<变更名>.sql`。
- 已发布的迁移脚本保持只读，后续修正通过新版本号提交。
- 保持表名、字段名与索引名为小写 `snake_case`。

## 管理端（`pig-ui`）约定

- 源码导入使用 `/@/` 别名指向 `pig-ui/src/`。
- 功能入口放在 `src/views/<功能>/index.vue`，共享组件放在 `src/components/` 并使用 `PascalCase.vue` 命名。
- 接口封装放在 `src/api/`，请求与响应类型放在 `src/types/`，统一调用 [request.ts](../../pig-ui/src/utils/request.ts) 并使用 `await` 处理异步结果。
- 使用 Vue 3 Composition API 与 `<script setup lang="ts">`，需要 `KeepAlive` 缓存的页面通过 `defineOptions({ name: '...' })` 声明匹配名称。
- 界面组件复用 Element Plus、Tailwind CSS 与 `src/theme/` 变量；中英文文案维护在 `src/i18n/`。
- 格式由 Oxfmt 与 Oxlint 约束：2 空格缩进、单引号、语句末尾分号、150 字符行宽。

## 移动端（`pig-uniapp`）约定

- 优先复用 [uView Pro](https://uviewpro.cn/) 的组件、[工具函数](https://uviewpro.cn/zh/tools/intro.html)和组合式函数。通过 [pages.config.ts](../../pig-uniapp/pages.config.ts) 的 `easycom` 自动引入 `u-*` 组件，工具函数优先使用 `import { $u } from 'uview-pro'`。
- 布局使用 uni-app 基础组件与 UnoCSS，颜色使用 uView Pro 主题变量。H5 保留原生导航与键盘操作语义。
- 接口请求统一通过 [request.ts](../../pig-uniapp/src/api/request.ts) 发起，复用现有鉴权与令牌刷新逻辑。
- 项目已安装 [uview-pro 技能](../../.agents/skills/uview-pro/SKILL.md)。编写页面前查阅组件 API 卡片，提交前运行 `pnpm lint`，其中的官方校验器会按实装版本检查组件属性、事件和插槽。

## 提交规范与一键自检

提交信息使用中文 Conventional Commits 格式，按路径分逻辑提交，例如：

```text
feat(asset): 新增资产台账分页与创建接口
fix(upms): 清理登录失败缓存
docs(guide): 重写快速开始与部署文档
```

提交前可按涉及模块运行对应修复与检查命令：

```sh
# 后端
mvn -B -ntp spring-javaformat:apply
mvn -B -ntp validate

# 管理端
pnpm --dir pig-ui lint:fix && pnpm --dir pig-ui fmt
pnpm --dir pig-ui lint && pnpm --dir pig-ui fmt:check

# 移动端
pnpm --dir pig-uniapp lint:fix && pnpm --dir pig-uniapp fmt
pnpm --dir pig-uniapp lint && pnpm --dir pig-uniapp fmt:check && pnpm --dir pig-uniapp type-check
```

---

[← 二次开发（下）：前端页面与权限](frontend-page.md) · [品牌替换 →](rebranding.md)
