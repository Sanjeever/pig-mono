<template>
  <div class="layout-padding">
    <div class="layout-padding-auto layout-padding-view">
      <ListToolbar :filtered="!!state.queryForm.dsName" @search="getDataList()" @reset="resetQuery" @refresh="getDataList(false)">
        <template #actions>
          <el-button v-if="selectObjs.length" type="danger" plain @click="handleDelete(selectObjs)"
            >{{ t('common.delBtn') }} ({{ selectObjs.length }})</el-button
          >
          <el-button icon="Plus" type="primary" @click="formDialogRef.openDialog()">{{ t('common.addBtn') }}</el-button>
        </template>
        <el-input
          v-model="state.queryForm.dsName"
          prefix-icon="Search"
          clearable
          :aria-label="t('datasourceconf.dsName')"
          :placeholder="t('datasourceconf.dsName')"
          @clear="resetQuery"
        />
      </ListToolbar>
      <el-table
        :data="state.dataList"
        @selection-change="handleSelectionChange"
        style="width: 100%"
        v-loading="state.loading"
        border
        :cell-style="tableStyle.cellStyle"
        :header-cell-style="tableStyle.headerCellStyle"
      >
        <el-table-column align="center" type="selection" width="40" />
        <el-table-column :label="t('datasourceconf.name')" prop="name" show-overflow-tooltip />
        <el-table-column :label="t('datasourceconf.dsName')" prop="dsName" show-overflow-tooltip />
        <el-table-column :label="t('datasourceconf.dsType')" prop="dsType" show-overflow-tooltip />
        <el-table-column :label="t('datasourceconf.username')" prop="username" show-overflow-tooltip />
        <el-table-column :label="t('datasourceconf.createTime')" prop="createTime" min-width="180" show-overflow-tooltip />
        <el-table-column :label="$t('common.action')" width="220" align="right">
          <template #default="scope">
            <el-button icon="document" @click="downloadDoc(scope.row.name)" text type="primary">{{ $t('datasourceconf.docBtn') }} </el-button>

            <el-button icon="edit" @click="formDialogRef.openDialog(scope.row.id)" text type="primary">{{ $t('common.editBtn') }} </el-button>

            <el-button icon="delete" @click="handleDelete([scope.row.id])" text type="primary">{{ $t('common.delBtn') }} </el-button>
          </template>
        </el-table-column>
      </el-table>
      <pagination @current-change="currentChangeHandle" @size-change="sizeChangeHandle" v-bind="state.pagination" />
    </div>

    <!-- 编辑、新增  -->
    <form-dialog @refresh="getDataList()" ref="formDialogRef" />
  </div>
</template>

<script lang="ts" name="systemDatasourceConf" setup>
import { BasicTableProps, useTable } from '/@/hooks/table';
import ListToolbar from '/@/components/ListToolbar.vue';
import { delObj, fetchList } from '/@/api/gen/datasource';
import { useMessage, useMessageBox } from '/@/hooks/message';
import { useI18n } from 'vue-i18n';
import { downBlobFile } from '/@/utils/other';

const FormDialog = defineAsyncComponent(() => import('./form.vue'));
const { t } = useI18n();
const formDialogRef = ref();
const selectObjs = ref<string[]>([]);

const state: BasicTableProps = reactive<BasicTableProps>({
  queryForm: {},
  pageList: fetchList,
  descs: ['create_time'],
});

const { getDataList, currentChangeHandle, sizeChangeHandle, tableStyle } = useTable(state);

const downloadDoc = (dsName: string) => {
  downBlobFile('/gen/dsconf/doc', { dsName }, `${dsName}.html`);
};

const resetQuery = () => {
  state.queryForm.dsName = '';
  getDataList();
};

const handleSelectionChange = (objs: { id: string }[]) => {
  selectObjs.value = objs.map(({ id }) => id);
};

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
