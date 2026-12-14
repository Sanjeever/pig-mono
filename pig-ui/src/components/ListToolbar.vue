<template>
  <header class="list-header">
    <h1>{{ $t(String($route.meta.title)) }}</h1>
    <div class="list-actions">
      <slot name="actions" />
    </div>
  </header>
  <div class="list-toolbar">
    <form class="list-filters" @submit.prevent="emit('search')">
      <slot />
      <el-button native-type="submit">{{ $t('common.queryBtn') }}</el-button>
      <el-button v-if="filtered" text @click="emit('reset')">{{ $t('common.resetBtn') }}</el-button>
    </form>
    <right-toolbar :search="false" :gutter="0" @query-table="emit('refresh')">
      <template #before-search>
        <slot name="tools" />
        <el-dropdown v-if="canImport || canExport" trigger="click" placement="bottom-end">
          <el-button icon="MoreFilled" :aria-label="$t('user.more')" />
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item v-if="canImport" icon="Upload" @click="emit('import')">{{ $t('common.importBtn') }}</el-dropdown-item>
              <el-dropdown-item v-if="canExport" icon="Download" @click="emit('export')">{{ $t('common.exportBtn') }}</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </template>
    </right-toolbar>
  </div>
</template>

<script setup lang="ts">
defineProps<{ filtered: boolean; canImport?: boolean; canExport?: boolean }>();
const emit = defineEmits(['search', 'reset', 'refresh', 'import', 'export']);
</script>

<style scoped lang="scss">
.list-header,
.list-toolbar,
.list-filters,
.list-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  :deep(.el-button + .el-button) {
    margin-left: 0;
  }
}
.list-header,
.list-toolbar {
  justify-content: space-between;
  margin-bottom: 16px;
}
.list-header h1 {
  font-size: 20px;
  font-weight: 600;
}
.list-filters {
  flex: 1 1 auto;
  :deep(> .el-input),
  :deep(> .el-select) {
    width: 180px;
  }
}
.list-toolbar :deep(.top-right-btn .el-row) {
  gap: 8px;
  align-items: center;
}
@media (max-width: 600px) {
  .list-header,
  .list-toolbar {
    margin-bottom: 10px;
  }
  .list-filters :deep(> .el-input),
  .list-filters :deep(> .el-select) {
    flex: 1 1 130px;
  }
}
</style>
