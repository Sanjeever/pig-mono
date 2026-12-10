# 二次开发（下）：前端页面与权限

接续[二次开发（上）：后端模块](backend-module.md)，本页在 `pig-ui` 中创建资产台账页面、注册菜单与按钮权限，并用不同角色完成端到端验收。

本页涉及的文件：

```text
pig-ui/src/
├── types/asset.ts               # 请求与响应类型
├── api/assets/ledger.ts         # 接口封装
└── views/assets/ledger/
    └── index.vue                # 列表与新增弹窗页面
pig-boot/src/main/resources/db/migration/
└── V2__create_asset_ledger.sql  # 追加菜单与按钮权限（若 V2 已执行则新建 V3）
```

## 1. 定义 TypeScript 类型

新建 `pig-ui/src/types/asset.ts`，集中声明列表项、分页参数与新增表单结构：

```ts
// pig-ui/src/types/asset.ts
export interface AssetItem {
  assetId: string | number;
  assetCode: string;
  assetName: string;
}

export interface AssetPageQuery {
  current: number;
  size: number;
  keyword?: string;
}

export interface AssetPageResult {
  records: AssetItem[];
  total: number;
  current: number;
  size: number;
}

export interface CreateAssetPayload {
  assetCode: string;
  assetName: string;
}
```

## 2. 封装接口请求

新建 `pig-ui/src/api/assets/ledger.ts`，复用 [request.ts](../../pig-ui/src/utils/request.ts)。该实例会自动附加 `Authorization` 令牌头，并按配置处理请求加密、响应解密以及 `code === 1` / `424` 令牌失效响应：

```ts
// pig-ui/src/api/assets/ledger.ts
import request from '/@/utils/request';
import type { AssetItem, AssetPageQuery, AssetPageResult, CreateAssetPayload } from '/@/types/asset';

export function fetchAssetPage(params: AssetPageQuery) {
  return request<AssetPageResult>({
    url: '/admin/assets/page',
    method: 'get',
    params,
  });
}

export function createAsset(data: CreateAssetPayload) {
  return request<AssetItem>({
    url: '/admin/assets',
    method: 'post',
    data,
  });
}
```

## 3. 编写管理页面

新建 `pig-ui/src/views/assets/ledger/index.vue`。页面通过 `v-auth="'asset_ledger_add'"` 控制新增按钮显隐，并通过 `defineOptions` 声明组件名称以便配合路由 `KeepAlive`：

```vue
<!-- pig-ui/src/views/assets/ledger/index.vue -->
<template>
  <div class="layout-padding">
    <div class="layout-padding-auto layout-padding-view">
      <el-form :inline="true" :model="query" @submit.prevent="handleSearch">
        <el-form-item label="资产名称">
          <el-input v-model="query.keyword" placeholder="输入关键词" clearable @clear="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button v-auth="'asset_ledger_add'" type="primary" plain @click="openCreateDialog">新增资产</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="records" row-key="assetId" border style="width: 100%">
        <el-table-column prop="assetCode" label="资产编号" min-width="180" show-overflow-tooltip />
        <el-table-column prop="assetName" label="资产名称" min-width="220" show-overflow-tooltip />
      </el-table>

      <el-pagination
        v-model:current-page="query.current"
        v-model:page-size="query.size"
        class="mt-4 justify-end"
        layout="total, sizes, prev, pager, next"
        :total="total"
        @current-change="loadPage"
        @size-change="handleSearch"
      />
    </div>

    <el-dialog v-model="dialogVisible" title="新增资产" width="440px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="88px">
        <el-form-item label="资产编号" prop="assetCode">
          <el-input v-model="form.assetCode" maxlength="64" show-word-limit />
        </el-form-item>
        <el-form-item label="资产名称" prop="assetName">
          <el-input v-model="form.assetName" maxlength="128" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { createAsset, fetchAssetPage } from '/@/api/assets/ledger';
import { useMessage } from '/@/hooks/message';
import type { AssetItem, AssetPageQuery, CreateAssetPayload } from '/@/types/asset';

defineOptions({ name: 'AssetLedger' });

const message = useMessage();
const loading = ref(false);
const submitting = ref(false);
const dialogVisible = ref(false);
const total = ref(0);
const records = ref<AssetItem[]>([]);
const formRef = ref<FormInstance>();

const query = reactive<AssetPageQuery>({
  current: 1,
  size: 10,
  keyword: '',
});

const form = reactive<CreateAssetPayload>({
  assetCode: '',
  assetName: '',
});

const rules: FormRules<CreateAssetPayload> = {
  assetCode: [
    { required: true, message: '请输入资产编号', trigger: 'blur' },
    { max: 64, message: '资产编号不能超过 64 个字符', trigger: 'blur' },
  ],
  assetName: [
    { required: true, message: '请输入资产名称', trigger: 'blur' },
    { max: 128, message: '资产名称不能超过 128 个字符', trigger: 'blur' },
  ],
};

async function loadPage() {
  loading.value = true;
  try {
    const res = await fetchAssetPage({ ...query });
    records.value = res.data.records;
    total.value = res.data.total;
  } catch (error: any) {
    message.error(error?.msg || '加载资产列表失败');
  } finally {
    loading.value = false;
  }
}

function handleSearch() {
  query.current = 1;
  void loadPage();
}

function handleReset() {
  query.keyword = '';
  handleSearch();
}

function openCreateDialog() {
  form.assetCode = '';
  form.assetName = '';
  dialogVisible.value = true;
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) return;

  submitting.value = true;
  try {
    await createAsset({ ...form });
    dialogVisible.value = false;
    await loadPage();
  } catch (error: any) {
    message.error(error?.msg || '新增资产失败');
  } finally {
    submitting.value = false;
  }
}

onMounted(() => {
  void loadPage();
});
</script>
```

需要复用通用表格 Hook、导出或国际化时，可参考 [岗位管理页面](../../pig-ui/src/views/admin/system/post/index.vue) 和 [岗位接口封装](../../pig-ui/src/api/admin/post.ts)。

## 4. 初始化菜单与按钮权限

整条鉴权链路依赖**完全一致的权限字符串**：

```mermaid
flowchart LR
    Menu["sys_menu.permission<br/>asset_ledger_add"] --> Role["sys_role_menu<br/>角色授权"]
    Role --> UI["Vue 模板<br/>v-auth=&quot;'asset_ledger_add'&quot;"]
    Role --> API["Controller 方法<br/>@HasPermission(&quot;asset_ledger_add&quot;)"]
```

先在数据库中确认示例菜单 ID `86000`～`86002` 未被占用：

```sql
SELECT menu_id, name
FROM sys_menu
WHERE menu_id BETWEEN 86000 AND 86010;
```

确认无冲突后，将以下语句追加到尚未执行的 `V2__create_asset_ledger.sql`（若 `V2` 已经执行，则新建 `V3__add_asset_ledger_menu.sql`）：

```sql
INSERT INTO sys_menu (menu_id, name, parent_id, path, permission, menu_type, visible, sort_order)
VALUES
    (86000, '资产台账', -1, '/assets/ledger/index', NULL, '0', '1', 10),
    (86001, '资产查看', 86000, NULL, 'asset_ledger_view', '1', '1', 1),
    (86002, '资产新增', 86000, NULL, 'asset_ledger_add', '1', '1', 2);
```

关键字段说明：

- `menu_type`：`'0'` 表示菜单，`'1'` 表示按钮权限项。
- `parent_id`：`-1` 表示一级菜单；放到已有目录下时改为对应目录的 `menu_id`。
- `path`：默认映射到 `pig-ui/src/views/` 下的同名文件（省略 `.vue`）。只有路由 URL 与组件路径需要分开时，才额外填写 `component` 字段，规则见 [backEnd.ts](../../pig-ui/src/router/backEnd.ts)。

> [!TIP]
> 如果某个发行版预置角色需要默认拥有这些权限，在同一条迁移脚本中按该角色的稳定标识补齐 `sys_role_menu` 关联记录；其余角色通过后台 **系统管理 → 权限管理 → 角色管理** 勾选分配。

## 5. 授权与验收

1. 带 `--spring.flyway.enabled=true` 重启后端，确认建表与菜单迁移成功。已有线上或测试环境的项目，同时在执行过旧版本迁移的测试库上重跑一次升级。
2. 用管理员账号登录，在角色管理中为以下 3 类测试账号分配权限。
3. **每次调整角色权限后，退出并重新登录对应测试账号**，逐项验证：

| 测试账号权限 | 预期结果 |
| --- | --- |
| 资产台账菜单 + `asset_ledger_view` + `asset_ledger_add` | 侧栏可见“资产台账”；能正常分页查询和新增资产；空值或重复资产编号返回明确错误提示。 |
| 资产台账菜单 + `asset_ledger_view` | 侧栏可见菜单并可查询；页面不显示“新增资产”按钮；直接调用 `POST /admin/assets` 被后端拒绝。 |
| 未分配资产台账相关权限 | 侧栏无“资产台账”菜单；直接调用 `GET /admin/assets/page` 被后端拒绝。 |

若菜单缺失、点击菜单打不开或接口被拒，见[常见问题 · 二次开发与权限](../reference/troubleshooting.md#二次开发与权限)。

## 6. 提交前检查与打包

先检查前端规范并构建，再回到根目录执行后端校验与测试：

```sh
cd pig-ui
pnpm lint
pnpm fmt:check
pnpm build
cd ..
mvn -B -ntp spring-javaformat:apply
mvn -B -ntp -DskipTests=false clean verify
```

---

[← 二次开发（上）：后端模块](backend-module.md) · [开发约定 →](conventions.md)
