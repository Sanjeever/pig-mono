<template>
  <div class="layout-padding">
    <div class="layout-padding-auto layout-padding-view">
      <ListToolbar
        :filtered="!!(state.queryForm.username || state.queryForm.phone || state.queryForm.deptId)"
        :can-import="auth('sys_user_export')"
        :can-export="auth('sys_user_export')"
        @search="getDataList()"
        @reset="resetQuery"
        @refresh="getDataList(false)"
        @import="excelUploadRef.show()"
        @export="exportExcel"
      >
        <template #actions>
          <el-button v-if="selectObjs.length && auth('sys_user_del')" type="danger" plain @click="handleDelete(selectObjs)"
            >{{ $t('common.delBtn') }} ({{ selectObjs.length }})</el-button
          >
          <el-button v-auth="'sys_user_add'" icon="Plus" type="primary" @click="userDialogRef.openDialog()">{{ $t('sysuser.addUser') }}</el-button>
        </template>
        <el-input
          v-model="state.queryForm.username"
          :aria-label="$t('sysuser.username')"
          :placeholder="$t('sysuser.username')"
          prefix-icon="Search"
          clearable
          @clear="getDataList()"
        />
        <el-input
          v-model="state.queryForm.phone"
          :aria-label="$t('sysuser.phone')"
          :placeholder="$t('sysuser.phone')"
          clearable
          @clear="getDataList()"
        />
        <el-tree-select
          v-model="state.queryForm.deptId"
          :data="departments"
          :props="{ value: 'id', label: 'name' }"
          check-strictly
          clearable
          filterable
          :aria-label="$t('sysuser.dept')"
          :placeholder="$t('sysuser.dept')"
          @change="getDataList()"
        />
        <template #tools>
          <UserColumnSettings :columns="columns" @reorder="reorderColumns" @visibility-change="setColumnVisibility" @reset="resetColumns" />
        </template>
      </ListToolbar>
      <el-table v-loading="state.loading" :data="state.dataList" @selection-change="handleSelectionChange" row-key="userId">
        <el-table-column :selectable="handleSelectable" type="selection" width="44" />
        <el-table-column
          v-for="(column, columnIndex) in visibleColumns"
          :key="column.key"
          :label="$t(column.labelKey)"
          :prop="column.prop"
          :min-width="column.key === 'phone' ? 138 : 100"
          :fixed="columnIndex === 0 ? column.fixed : undefined"
          show-overflow-tooltip
        >
          <template #default="scope">
            <template v-if="column.key === 'post'">
              {{ scope.row.postList?.map((item) => item.postName).join(', ') }}
            </template>
            <template v-else-if="column.key === 'role'">
              {{ scope.row.roleList?.map((item) => item.roleName).join(', ') }}
            </template>
            <el-switch
              v-else-if="column.key === 'lockFlag'"
              v-model="scope.row.lockFlag"
              @change="changeSwitch(scope.row)"
              active-value="0"
              inactive-value="9"
            ></el-switch>
            <span v-else>{{ scope.row[column.prop || column.key] }}</span>
          </template>
        </el-table-column>
        <el-table-column :label="$t('common.action')" width="140" fixed="right" align="right">
          <template #default="{ row }">
            <div class="flex items-center justify-end gap-3">
              <el-button v-if="auth('sys_user_edit')" link type="primary" @click="userDialogRef.openDialog(row.userId)">{{
                $t('common.editBtn')
              }}</el-button>
              <el-dropdown v-if="auth('sys_user_edit') || (auth('sys_user_del') && row.username !== 'admin')" trigger="click" placement="bottom-end">
                <el-button text icon="MoreFilled" :aria-label="$t('user.more') + ' ' + row.username" />
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item v-if="auth('sys_user_edit')" @click="resetPassword(row)">{{ $t('sysuser.resetPassword') }}</el-dropdown-item>
                    <el-dropdown-item v-if="auth('sys_user_del') && row.username !== 'admin'" @click="handleDelete([row.userId])">
                      <span class="text-[var(--el-color-danger)]">{{ $t('common.delBtn') }}</span>
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <pagination v-bind="state.pagination" @current-change="currentChangeHandle" @size-change="sizeChangeHandle" />
    </div>

    <user-form ref="userDialogRef" @refresh="getDataList(false)" :deptId="state.queryForm.deptId" />

    <upload-excel
      ref="excelUploadRef"
      :title="$t('sysuser.importUserTip')"
      temp-url="/admin/sys-file/local/file/user.xlsx"
      url="/admin/user/import"
      @refreshDataList="getDataList"
    />
  </div>
</template>

<script lang="ts" name="systemUser" setup>
import { delObj, pageList, putObj } from '/@/api/admin/user';
import { deptTree } from '/@/api/admin/dept';
import { BasicTableProps, useTable } from '/@/hooks/table';
import { useMessage, useMessageBox } from '/@/hooks/message';
import { useI18n } from 'vue-i18n';
import { clearMaskedFields } from '/@/utils/validate';
import { useUserTableColumns } from './components/useUserTableColumns';

import ListToolbar from '/@/components/ListToolbar.vue';
import { ElMessageBox } from 'element-plus';
import { auth } from '/@/utils/authFunction';
import { useSiteConfig } from '/@/stores/siteConfig';
import { getPasswordRuleMessage, validatePasswordByRule } from '/@/utils/passwordRule';

const UserForm = defineAsyncComponent(() => import('./form.vue'));
const UserColumnSettings = defineAsyncComponent(() => import('./components/UserColumnSettings.vue'));

const { t } = useI18n();

// 定义变量内容
const userDialogRef = ref();
const excelUploadRef = ref();
const { siteConfig } = storeToRefs(useSiteConfig());

const { columns, visibleColumns, reorderColumns, setColumnVisibility, resetColumns } = useUserTableColumns();

/**
 * 多选相关变量
 */
const selectObjs = ref<string[]>([]);

/**
 * 表格状态配置
 * @property {Object} queryForm - 查询表单
 * @property {string} queryForm.deptId - 部门ID
 * @property {string} queryForm.username - 用户名
 * @property {string} queryForm.phone - 手机号
 * @property {Function} pageList - 分页查询API
 */
const state: BasicTableProps = reactive<BasicTableProps>({
  queryForm: {
    deptId: '',
    username: '',
    phone: '',
  },
  pageList: pageList,
});
const { getDataList, currentChangeHandle, sizeChangeHandle, downBlobFile } = useTable(state);
const departments = shallowRef([]);
onMounted(async () => {
  const { data } = await deptTree();
  departments.value = data;
});

const resetQuery = () => {
  Object.assign(state.queryForm, { deptId: '', username: '', phone: '' });
  getDataList();
};

/**
 * 导出用户数据为 Excel 文件
 */
const exportExcel = () => {
  downBlobFile('/admin/user/export', { ...state.queryForm, ids: selectObjs.value }, 'users.xlsx');
};

/**
 * 判断表格行是否可选择
 * @param {any} row - 表格行数据
 * @returns {boolean} admin 用户不可选择
 */
const handleSelectable = (row: any) => {
  return row.username !== 'admin';
};

/**
 * 多选事件处理
 * @param {Array} objs - 选中的用户对象数组
 */
const handleSelectionChange = (objs: { userId: string }[]) => {
  selectObjs.value = objs.map(({ userId }) => userId);
};

/**
 * 删除用户
 * @param {string[]} ids - 要删除的用户ID数组
 */
const handleDelete = async (ids: string[]) => {
  try {
    await useMessageBox().confirm(t('common.delConfirmText'));
  } catch {
    return;
  }

  try {
    await delObj(ids);
    getDataList();
    useMessage().success(t('common.delSuccessText'));
  } catch (err: any) {
    useMessage().error(err.msg);
  }
};

/**
 * 切换用户状态
 * @param {any} row - 用户行数据
 * @description 修改用户锁定状态（lockFlag: '0'-正常，'9'-锁定）
 */
const changeSwitch = async (row: any) => {
  // 清除敏感字段，避免误修改
  clearMaskedFields(row, ['password', 'phone']);
  await putObj(row);
  useMessage().success(t('common.optSuccessText'));
  getDataList();
};

const resetPassword = async (row: { username: string; userId: string }) => {
  const rule = siteConfig.value.passwordRule;
  const result = await ElMessageBox.prompt(row.username, t('sysuser.resetPassword'), {
    inputType: 'password',
    inputPlaceholder: t('sysuser.inputPasswordTip'),
    inputValidator: (value) => (!!value && validatePasswordByRule(value, rule)) || getPasswordRuleMessage(rule, t),
    closeOnClickModal: false,
  }).catch((reason) => {
    if (reason !== 'cancel' && reason !== 'close') throw reason;
  });
  if (!result) return;
  const payload = { ...row, password: result.value };
  clearMaskedFields(payload, ['phone']);
  await putObj(payload);
  getDataList(false);
};
</script>
