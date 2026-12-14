<template>
  <div class="layout-padding">
    <splitpanes :horizontal="narrow">
      <pane :size="narrow ? 40 : 30">
        <div class="layout-padding-auto layout-padding-view">
          <header class="flex items-center justify-between mb-4 gap-2">
            <h1 class="text-xl font-semibold">{{ t(String($route.meta.title)) }}</h1>
            <div class="flex gap-2">
              <el-button type="primary" icon="Plus" @click="dicDialogRef.openDialog()">{{ t('common.addBtn') }}</el-button>
              <el-dropdown trigger="click" placement="bottom-end">
                <el-button icon="MoreFilled" :aria-label="$t('user.more')" />
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item icon="Refresh" @click="handleRefreshCache">{{ t('common.refreshCacheBtn') }}</el-dropdown-item>
                    <el-dropdown-item icon="Download" @click="exportExcel">{{ t('common.exportBtn') }}</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </header>
          <el-scrollbar>
            <query-tree
              ref="dictTreeRef"
              :query="state.queryList"
              :current-node-key="selected?.id"
              @node-click="handleNodeClick"
              :placeholder="t('sysdict.searchPlaceholder')"
            >
              <template #default="{ data }">
                <span class="custom-tree-node">
                  <span class="label">{{ data.description }}</span>
                  <span class="code">{{ data.dictType }}</span>
                  <span class="do">
                    <el-button-group>
                      <el-button
                        icon="edit"
                        size="small"
                        :aria-label="t('common.editBtn')"
                        @click.stop="dicDialogRef.openDialog(data.id)"
                      ></el-button>
                      <el-tooltip :content="t('sysdict.deleteDisabledTip')" :disabled="data.systemFlag === '0'" placement="top">
                        <span style="margin-left: 12px">
                          <el-button
                            :disabled="data.systemFlag !== '0'"
                            icon="delete"
                            :aria-label="t('common.delBtn')"
                            size="small"
                            @click.stop="handleDelete([data.id])"
                          ></el-button>
                        </span>
                      </el-tooltip>
                    </el-button-group>
                  </span>
                </span>
              </template>
            </query-tree>
          </el-scrollbar>
        </div>
      </pane>
      <pane>
        <DicDialog @refresh="handleRefreshTree" ref="dicDialogRef" />
        <dict-item-dialog v-if="selected" :key="selected.id" :dict="selected" />
        <div v-else class="layout-padding-view"></div>
      </pane>
    </splitpanes>
  </div>
</template>

<script lang="ts" name="systemDic" setup>
import { delObj, fetchList, refreshCache } from '/@/api/admin/dict';
import { useMessage, useMessageBox } from '/@/hooks/message';
import { useI18n } from 'vue-i18n';
import { downBlobFile } from '/@/utils/other';
import { useMediaQuery } from '@vueuse/core';

/**
 * 异步组件引入
 */
const DicDialog = defineAsyncComponent(() => import('./form.vue'));
const DictItemDialog = defineAsyncComponent(() => import('./dictItem/index.vue'));
const QueryTree = defineAsyncComponent(() => import('/@/components/QueryTree/index.vue'));

/**
 * 国际化工具
 */
const { t } = useI18n();

/**
 * 字典对话框引用
 */
const dicDialogRef = ref();

/**
 * 字典树引用
 */
const dictTreeRef = ref();

interface Dictionary {
  id: string;
  dictType: string;
  description: string;
}
const selected = shallowRef<Dictionary>();
const narrow = useMediaQuery('(max-width: 850px)');

/**
 * 组件状态
 */
const state = reactive({
  /**
   * 查询表单参数
   */
  queryForm: {},
  /**
   * 查询列表方法
   * @param name - 搜索关键词（字典项或名称）
   * @returns 字典列表数据
   */
  queryList: async (name?: string) => {
    const result = await fetchList({ name });
    selected.value = result.data.find((item: Dictionary) => item.id === selected.value?.id) ?? result.data[0];
    return result;
  },
});

/**
 * 导出Excel文件
 */
const exportExcel = (): void => {
  downBlobFile('/admin/dict/export', state.queryForm, 'dict.xlsx');
};

/**
 * 刷新字典缓存
 */
const handleRefreshCache = async (): Promise<void> => {
  try {
    await refreshCache();
    useMessage().success(t('sysdict.refreshCacheSuccess'));
  } catch (err: any) {
    useMessage().error(err.msg);
  }
};

/**
 * 点击树节点，打开字典项列表
 * @param data - 树节点数据
 */
const handleNodeClick = (data: Dictionary): void => {
  selected.value = data;
};

/**
 * 刷新树并选中指定节点
 * @param data - 需要选中的节点数据
 */
const handleRefreshTree = (data: Dictionary): void => {
  selected.value = data;
  dictTreeRef.value.getdeptTree();
};

/**
 * 删除字典
 * @param ids - 字典ID数组
 */
const handleDelete = async (ids: string[]): Promise<void> => {
  try {
    await useMessageBox().confirm(t('common.delConfirmText'));
  } catch {
    return;
  }

  try {
    await delObj(ids);
    useMessage().success(t('common.delSuccessText'));
    await dictTreeRef.value.getdeptTree();
  } catch (err: any) {
    useMessage().error(err.msg);
  }
};
</script>

<style scoped>
.menu:deep(.el-tree-node__label) {
  display: flex;
  flex: 1;
  height: 100%;
}
.custom-tree-node {
  min-width: 0;
  gap: 6px;
  display: flex;
  flex: 1;
  align-items: center;
  justify-content: space-between;
  font-size: 14px;
  padding-right: 24px;
  height: 100%;
}
.custom-tree-node .label {
  overflow: hidden;
  text-overflow: ellipsis;
}
.custom-tree-node .code {
  font-size: 12px;
  color: #999;
}
.custom-tree-node .do {
  display: none;
}
.custom-tree-node:hover .code {
  display: none;
}
.custom-tree-node:hover .do {
  display: inline-block;
}
</style>
