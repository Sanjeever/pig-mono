<template>
  <div class="layout-padding">
    <div class="layout-padding-auto layout-padding-view">
      <ListToolbar
        :filtered="!!state.queryForm.deptName"
        can-import
        :can-export="auth('sys_dept_add')"
        @search="filter"
        @reset="resetQuery"
        @refresh="getDataList"
        @import="excelUploadRef.show()"
        @export="exportExcel"
      >
        <template #actions>
          <el-button v-if="!defaultTreeViewRef" icon="Plus" type="primary" v-auth="'sys_dept_add'" @click="tableViewRef.handleAdd()">{{
            $t('common.addBtn')
          }}</el-button>
        </template>
        <el-input
          v-model="state.queryForm.deptName"
          prefix-icon="Search"
          clearable
          :aria-label="$t('sysdept.name')"
          :placeholder="$t('sysdept.name')"
          @clear="filter"
        />
        <template #tools>
          <el-button @click="handleExpand">{{ $t('common.expandBtn') }}</el-button>
          <el-button icon="Grid" :title="$t('queryTree.view')" :aria-label="$t('queryTree.view')" @click="handleView" />
        </template>
      </ListToolbar>

      <tree-view ref="treeViewRef" v-if="defaultTreeViewRef" />
      <table-view ref="tableViewRef" v-if="!defaultTreeViewRef" />

      <upload-excel
        ref="excelUploadRef"
        :title="$t('sysdept.importTip')"
        url="/admin/dept/import"
        temp-url="/admin/sys-file/local/file/dept.xlsx"
        @refreshDataList="getDataList"
      />
    </div>
  </div>
</template>

<script lang="ts" name="systemDept" setup>
import { downBlobFile } from '/@/utils/other';
import ListToolbar from '/@/components/ListToolbar.vue';
import { auth } from '/@/utils/authFunction';

const TreeView = defineAsyncComponent(() => import('./tree-view.vue'));
const TableView = defineAsyncComponent(() => import('./table-view.vue'));

/** 是否默认使用树形视图（true=树形，false=表格） */
const defaultTreeViewRef = ref(true);

/** 树形视图组件引用 */
const treeViewRef = ref();

/** 表格视图组件引用 */
const tableViewRef = ref();

/** Excel上传组件引用 */
const excelUploadRef = ref();

/**
 * 组件状态
 * @property {Object} queryForm - 查询表单
 * @property {string} queryForm.deptName - 部门名称
 */
const state = reactive({
  queryForm: {
    deptName: '',
  },
});

/**
 * 过滤节点
 * @description 根据当前视图类型（树形/表格）调用对应的过滤方法
 */
const filter = () => {
  if (defaultTreeViewRef.value) {
    treeViewRef.value.filter(state.queryForm.deptName);
  } else {
    tableViewRef.value.state.queryForm.deptName = state.queryForm.deptName;
    tableViewRef.value.getDataList();
  }
};

/**
 * 切换视图模式
 * @description 在树形视图和表格视图之间切换
 */
const handleView = () => {
  defaultTreeViewRef.value = !defaultTreeViewRef.value;
};

/**
 * 处理展开/折叠树
 * @description 根据当前视图类型调用对应的展开/折叠方法
 */
const handleExpand = () => {
  if (defaultTreeViewRef.value) {
    treeViewRef.value.handleExpand();
  } else {
    tableViewRef.value.handleExpand();
  }
};

/**
 * 导出部门数据为Excel文件
 */
const exportExcel = () => {
  downBlobFile('/admin/dept/export', state.queryForm, 'dept.xlsx');
};

/**
 * 获取数据列表
 * @description 根据当前视图类型调用对应的数据获取方法
 */
const getDataList = () => {
  if (defaultTreeViewRef.value) {
    treeViewRef.value.getOrgData();
  } else {
    tableViewRef.value.getDataList();
  }
};

/**
 * 重置查询条件
 * @description 清空表单字段并重新加载数据
 */
const resetQuery = () => {
  state.queryForm.deptName = '';
  filter();
};
</script>
