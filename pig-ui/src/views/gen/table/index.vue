<template>
  <div class="layout-padding">
    <div class="layout-padding-auto layout-padding-view">
      <ListToolbar
        :filtered="!!state.queryForm.tableName"
        can-export
        @search="getDataList()"
        @reset="resetQuery"
        @refresh="getDataList(false)"
        @export="exportExcel"
      >
        <template #actions>
          <el-button v-if="state.selectObjs.length" type="primary" @click="openBatchGenDialog" :disabled="state.selectObjs.length > 5">
            {{ t('gen.batchGenBtn') }} ({{ state.selectObjs.length }})
          </el-button>
        </template>
        <el-select @change="getDataList()" :aria-label="t('table.source')" v-model="state.queryForm.dsName">
          <el-option :label="t('table.defaultSource')" value="master" />
          <el-option v-for="ds in datasourceList" :key="ds.id" :label="ds.name" :value="ds.name" />
        </el-select>
        <el-input
          v-model="state.queryForm.tableName"
          prefix-icon="Search"
          clearable
          :aria-label="t('table.tableName')"
          :placeholder="t('table.tableName')"
          @clear="resetQuery"
        />
      </ListToolbar>
      <el-table
        ref="tableRef"
        :data="state.dataList"
        row-key="name"
        style="width: 100%"
        v-loading="state.loading"
        border
        @selection-change="handleSelectionChange"
        @row-click="handleRowClick"
        :cell-style="tableStyle.cellStyle"
        :header-cell-style="tableStyle.headerCellStyle"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column :label="t('table.tableName')" prop="name" show-overflow-tooltip />
        <el-table-column :label="t('table.tableDesc')" prop="comment" show-overflow-tooltip />
        <el-table-column :label="t('table.createTime')" prop="createTime" show-overflow-tooltip />
        <el-table-column :label="$t('common.action')" width="250">
          <template #default="scope">
            <el-button icon="Refresh" @click="syncTable(scope.row)" text type="primary">
              {{ $t('gen.syncBtn') }}
            </el-button>
            <el-button icon="FolderOpened" @click="openGen(scope.row)" text type="primary">{{ $t('gen.genBtn') }} </el-button>
          </template>
        </el-table-column>
      </el-table>
      <pagination @current-change="currentChangeHandle" @size-change="sizeChangeHandle" v-bind="state.pagination" />
    </div>
    <BatchGenDialog ref="batchGenDialogRef" />
  </div>
</template>

<script lang="ts" name="systemTable" setup>
import { BasicTableProps, useTable } from '/@/hooks/table';
import { fetchList, useSyncTableApi, useTableApi } from '/@/api/gen/table';
import { list } from '/@/api/gen/datasource';
import { useMessage } from '/@/hooks/message';
import { useI18n } from 'vue-i18n';
import { validateNull } from '/@/utils/validate';
import BatchGenDialog from './batchGenDialog.vue';
import { ElMessage } from 'element-plus';
import ListToolbar from '/@/components/ListToolbar.vue';

const router = useRouter();
const { t } = useI18n();
const tableRef = ref();
const datasourceList = ref();
const batchGenDialogRef = ref();

const state: BasicTableProps = reactive<BasicTableProps>({
  queryForm: {
    dsName: 'master',
  },
  pageList: fetchList,
  createdIsNeed: false,
  selectObjs: [],
});

const { getDataList, currentChangeHandle, sizeChangeHandle, downBlobFile, tableStyle } = useTable(state);

onMounted(() => {
  list().then((res) => {
    datasourceList.value = res.data;
    if (datasourceList.value.length > 0) {
      state.queryForm.dsName = datasourceList.value[0].name;
    }
    getDataList();
  });
});

const openGen = (row: any) => {
  useTableApi(state.queryForm.dsName, row.name)
    .then((res) => {
      if (validateNull(res.data.fieldList)) {
        syncTable(row);
      }
    })
    .finally(() => {
      router.push({
        path: '/gen/gener/index',
        query: {
          tableName: row.name,
          dsName: state.queryForm.dsName,
        },
      });
    });
};

const syncTable = (row: any) => {
  useSyncTableApi(state.queryForm.dsName, row.name).then(() => {
    useMessage().success(t('common.optSuccessText'));
  });
};

const resetQuery = () => {
  state.queryForm.tableName = '';
  getDataList();
};

const exportExcel = () => {
  downBlobFile('/gen/table/export', state.queryForm, 'table.xlsx');
};

const handleRowClick = (row: any) => {
  tableRef.value?.toggleRowSelection(row);
};

const handleSelectionChange = (selection: any[]) => {
  state.selectObjs = selection;
  if (selection.length > 5) {
    ElMessage.warning(t('gen.selectionLimitFive'));
  }
};

const openBatchGenDialog = () => {
  batchGenDialogRef.value.openDialog(state.selectObjs, state.queryForm.dsName);
};
</script>
