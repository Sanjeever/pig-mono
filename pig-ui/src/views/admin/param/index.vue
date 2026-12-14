<template>
  <div class="layout-padding">
    <div class="layout-padding-auto layout-padding-view">
      <ListToolbar
        :filtered="!!(state.queryForm.publicName || state.queryForm.publicKey || state.queryForm.systemFlag)"
        :can-export="auth('sys_syspublicparam_del')"
        @search="getDataList()"
        @reset="resetQuery"
        @refresh="getDataList(false)"
        @export="exportExcel"
      >
        <template #actions>
          <el-button v-if="selectObjs.length && auth('sys_syspublicparam_del')" plain type="danger" @click="handleDelete(selectObjs)"
            >{{ t('common.delBtn') }} ({{ selectObjs.length }})</el-button
          >
          <el-button v-auth="'sys_syspublicparam_add'" icon="Plus" type="primary" @click="formDialogRef.openDialog()">{{
            t('common.addBtn')
          }}</el-button>
        </template>
        <el-input
          v-model="state.queryForm.publicName"
          prefix-icon="Search"
          clearable
          :aria-label="t('param.publicName')"
          :placeholder="t('param.publicName')"
          @clear="getDataList()"
        />
        <el-input
          v-model="state.queryForm.publicKey"
          clearable
          :aria-label="t('param.publicKey')"
          :placeholder="t('param.publicKey')"
          @clear="getDataList()"
        />
        <el-select
          v-model="state.queryForm.systemFlag"
          clearable
          :aria-label="t('param.systemFlag')"
          :placeholder="t('param.systemFlag')"
          @change="getDataList()"
        >
          <el-option v-for="item in dict_type" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <template #tools>
          <el-button v-auth="'sys_syspublicparam_del'" @click="handleRefreshCache">{{ t('common.refreshCacheBtn') }}</el-button>
        </template>
      </ListToolbar>
      <el-table
        :data="state.dataList"
        @selection-change="handleSelectionChange"
        style="width: 100%"
        row-key="publicId"
        v-loading="state.loading"
        border
        :cell-style="tableStyle.cellStyle"
        :header-cell-style="tableStyle.headerCellStyle"
      >
        <el-table-column :selectable="handleSelectable" align="center" type="selection" width="40" />
        <el-table-column :label="t('param.publicName')" prop="publicName" show-overflow-tooltip />
        <el-table-column :label="t('param.publicKey')" prop="publicKey" show-overflow-tooltip />
        <el-table-column :label="t('param.publicValue')" prop="publicValue" show-overflow-tooltip />
        <el-table-column :label="t('param.status')" prop="status" show-overflow-tooltip>
          <template #default="scope">
            <dict-tag :options="status_type" :value="scope.row.status"></dict-tag>
          </template>
        </el-table-column>
        <el-table-column :label="t('param.createTime')" prop="createTime" min-width="180" show-overflow-tooltip />
        <el-table-column :label="t('param.systemFlag')" prop="systemFlag" show-overflow-tooltip>
          <template #default="scope">
            <dict-tag :options="dict_type" :value="scope.row.systemFlag"></dict-tag>
          </template>
        </el-table-column>
        <el-table-column :label="t('common.action')" width="150">
          <template #default="scope">
            <el-button icon="edit-pen" @click="formDialogRef.openDialog(scope.row.publicId)" text type="primary"
              >{{ t('common.editBtn') }}
            </el-button>

            <el-tooltip :content="t('sysdict.deleteDisabledTip')" :disabled="scope.row.systemFlag === '0'" placement="top">
              <span style="margin-left: 12px">
                <el-button
                  icon="delete"
                  v-auth="'sys_syspublicparam_del'"
                  :disabled="scope.row.systemFlag !== '0'"
                  @click="handleDelete([scope.row.publicId])"
                  text
                  type="primary"
                >
                  {{ t('common.delBtn') }}
                </el-button>
              </span>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>
      <pagination @current-change="currentChangeHandle" @size-change="sizeChangeHandle" v-bind="state.pagination" />
    </div>

    <!-- 编辑、新增  -->
    <form-dialog @refresh="getDataList()" ref="formDialogRef" />
  </div>
</template>

<script lang="ts" name="systemSysPublicParam" setup>
import { BasicTableProps, useTable } from '/@/hooks/table';
import { auth } from '/@/utils/authFunction';
import ListToolbar from '/@/components/ListToolbar.vue';
import { delObj, fetchList, refreshCache } from '/@/api/admin/param';
import { useMessage, useMessageBox } from '/@/hooks/message';
import { useDict } from '/@/hooks/dict';
import { useI18n } from 'vue-i18n';

// 引入组件
const FormDialog = defineAsyncComponent(() => import('./form.vue'));
const { t } = useI18n();
// 定义查询字典

const { dict_type, status_type } = useDict('dict_type', 'status_type');
// 定义变量内容
const formDialogRef = ref();
const selectObjs = ref<string[]>([]);

const state: BasicTableProps = reactive<BasicTableProps>({
  queryForm: {
    systemFlag: '',
  },
  pageList: fetchList,
  descs: ['create_time'],
});

//  table hook
const { getDataList, currentChangeHandle, sizeChangeHandle, downBlobFile, tableStyle } = useTable(state);

// 清空搜索条件
const resetQuery = () => {
  Object.assign(state.queryForm, { publicName: '', publicKey: '', systemFlag: '' });
  getDataList();
};

// 是否可以多选
const handleSelectable = (row: any) => {
  // 系统类不可多选删除
  return row.systemFlag !== '1';
};

// 导出excel
const exportExcel = () => {
  downBlobFile('/admin/param/export', { ...state.queryForm, ids: selectObjs.value }, 'param.xlsx');
};

const handleRefreshCache = async () => {
  try {
    await refreshCache();
    useMessage().success(t('param.syncSuccess'));
  } catch (err: any) {
    useMessage().error(err.msg);
  }
};

// 多选事件
const handleSelectionChange = (objs: { publicId: string }[]) => {
  selectObjs.value = objs.map(({ publicId }) => publicId);
};

// 删除操作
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
