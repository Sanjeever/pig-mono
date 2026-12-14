<template>
  <div class="layout-padding">
    <div class="layout-padding-auto layout-padding-view">
      <ListToolbar
        :filtered="!!state.queryForm.roleName"
        :can-import="auth('sys_role_export')"
        :can-export="auth('sys_role_export')"
        @search="getDataList()"
        @reset="resetQuery"
        @refresh="getDataList(false)"
        @import="excelUploadRef.show()"
        @export="exportExcel"
      >
        <template #actions>
          <el-button v-if="selectObjs.length && auth('sys_role_del')" type="danger" plain @click="handleDelete(selectObjs)"
            >{{ $t('common.delBtn') }} ({{ selectObjs.length }})</el-button
          >
          <el-button icon="Plus" type="primary" @click="roleDialogRef.openDialog()" v-auth="'sys_role_add'">{{ $t('common.addBtn') }}</el-button>
        </template>
        <el-input
          v-model="state.queryForm.roleName"
          prefix-icon="Search"
          clearable
          :aria-label="$t('sysrole.roleName')"
          :placeholder="$t('sysrole.roleName')"
          @clear="getDataList()"
        />
      </ListToolbar>
      <el-table :data="state.dataList" v-loading="state.loading" style="width: 100%" row-key="roleId" @selection-change="handleSelectionChange">
        <el-table-column type="selection" :selectable="handleSelectable" width="50" align="center" />
        <el-table-column prop="roleName" :label="$t('sysrole.roleName')" show-overflow-tooltip></el-table-column>
        <el-table-column prop="roleCode" :label="$t('sysrole.roleCode')" show-overflow-tooltip></el-table-column>
        <el-table-column prop="roleDesc" :label="$t('sysrole.roleDesc')" show-overflow-tooltip></el-table-column>
        <el-table-column prop="createTime" min-width="180" :label="$t('sysrole.createTime')" show-overflow-tooltip />
        <el-table-column :label="$t('common.action')" width="200" align="right" fixed="right">
          <template #default="{ row }">
            <div class="flex justify-end items-center gap-3">
              <el-button link type="primary" v-auth="'sys_role_edit'" @click="roleDialogRef.openDialog(row.roleId)">{{
                $t('common.editBtn')
              }}</el-button>
              <el-button link type="primary" v-auth="'sys_role_perm'" @click="permessionRef.openDialog(row)">{{
                $t('sysrole.permissionTip')
              }}</el-button>
              <el-dropdown v-if="auth('sys_role_edit') || auth('sys_role_del')" trigger="click" placement="bottom-end">
                <el-button text icon="MoreFilled" :aria-label="$t('user.more') + ' ' + row.roleName" />
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item v-if="auth('sys_role_edit')" @click="roleWidgetRef.open(row.roleId, row.roleName)">{{
                      $t('sysrole.homePage')
                    }}</el-dropdown-item>
                    <el-dropdown-item v-if="auth('sys_role_del')" :disabled="String(row.roleId) === '1'" @click="handleDelete([row.roleId])">{{
                      $t('common.delBtn')
                    }}</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <pagination @size-change="sizeChangeHandle" @current-change="currentChangeHandle" v-bind="state.pagination" />
    </div>

    <!-- 角色编辑、新增  -->
    <role-dialog ref="roleDialogRef" @refresh="getDataList()" />
    <!-- 导入角色 -->
    <upload-excel
      ref="excelUploadRef"
      :title="$t('sysrole.importRoleTip')"
      url="/admin/role/import"
      temp-url="/admin/sys-file/local/file/role.xlsx"
      @refreshDataList="getDataList"
    />
    <!-- 授权 -->
    <permession ref="permessionRef" />
    <!-- 首页配置 -->
    <RoleWidgetConfig ref="roleWidgetRef" />
  </div>
</template>

<script setup lang="ts" name="systemRole">
import { BasicTableProps, useTable } from '/@/hooks/table';
import ListToolbar from '/@/components/ListToolbar.vue';
import { auth } from '/@/utils/authFunction';
import { pageList, delObj } from '/@/api/admin/role';
import { useMessage, useMessageBox } from '/@/hooks/message';
import { useI18n } from 'vue-i18n';

// 引入组件
const RoleDialog = defineAsyncComponent(() => import('./form.vue'));
const Permession = defineAsyncComponent(() => import('./permession.vue'));
import RoleWidgetConfig from './widget.vue';
const { t } = useI18n();

// 定义变量内容
const roleDialogRef = ref();
const permessionRef = ref();
const excelUploadRef = ref();
const roleWidgetRef = ref();

/**
 * 多选相关变量
 */
const selectObjs = ref<string[]>([]);

/**
 * 表格状态配置
 * @property {Object} queryForm - 查询表单
 * @property {string} queryForm.roleName - 角色名称
 * @property {Function} pageList - 分页查询API
 * @property {string[]} descs - 降序排序字段
 */
const state: BasicTableProps = reactive<BasicTableProps>({
  queryForm: {
    roleName: '',
  },
  pageList: pageList,
  descs: ['create_time'],
});

//  table hook
const { getDataList, currentChangeHandle, sizeChangeHandle, downBlobFile } = useTable(state);

/**
 * 重置搜索条件
 * @description 清空表单字段并重新加载数据
 */
const resetQuery = () => {
  state.queryForm.roleName = '';
  getDataList();
};

/**
 * 导出角色数据为 Excel 文件
 */
const exportExcel = () => {
  downBlobFile('/admin/role/export', { ...state.queryForm, ids: selectObjs.value }, 'role.xlsx');
};

/**
 * 判断表格行是否可选择
 * @param {any} row - 表格行数据
 * @returns {boolean} 系统管理员角色（roleId='1'）不可选择
 */
const handleSelectable = (row: any) => {
  return String(row.roleId) !== '1';
};

/**
 * 多选事件处理
 * @param {Array} objs - 选中的角色对象数组
 */
const handleSelectionChange = (objs: { roleId: string }[]) => {
  selectObjs.value = objs.map(({ roleId }) => roleId);
};

/**
 * 删除角色
 * @param {string[]} ids - 要删除的角色ID数组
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
</script>
