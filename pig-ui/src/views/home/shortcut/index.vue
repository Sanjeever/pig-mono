<template>
  <section class="p-5">
    <header class="flex items-center justify-between mb-4">
      <h2 class="font-semibold">{{ $t('home.quickNavigationToolsTip') }}</h2>
      <el-button v-if="!editing" link type="primary" @click="edit">{{ $t('common.editBtn') }}</el-button>
      <div v-else>
        <el-button link @click="editing = false">{{ $t('common.cancelButtonText') }}</el-button>
        <el-button link type="primary" @click="save">{{ $t('home.widgets.done') }}</el-button>
      </div>
    </header>
    <el-select
      v-if="editing"
      v-model="draft"
      multiple
      filterable
      :multiple-limit="themeConfig.quickLinkNum"
      :aria-label="$t('home.quickNavigationToolsTip')"
      :placeholder="$t('user.title2')"
    >
      <el-option v-for="item in menus" :key="item.path" :value="item.path" :label="title(item)" />
    </el-select>
    <div v-else class="shortcuts">
      <ShortcutCard
        v-for="item in shortcuts"
        :key="item.path"
        :path="item.path"
        :icon="item.meta?.icon"
        :label="String(item.meta?.title || item.name)"
      />
    </div>
    <div v-if="recent.length" class="flex flex-wrap items-center gap-x-5 gap-y-2 mt-5">
      <h2 class="text-sm text-[var(--el-text-color-secondary)]">{{ $t('home.recent') }}</h2>
      <router-link v-for="item in recent" :key="item.path" :to="item.path" class="hover:underline">{{ title(item) }}</router-link>
    </div>
  </section>
</template>

<script setup lang="ts" name="Shortcut">
import { useI18n } from 'vue-i18n';
import { useTagsViewRoutes } from '/@/stores/tagsViewRoutes';
import { useRoutesList } from '/@/stores/routesList';
import { useThemeConfig } from '/@/stores/themeConfig';
import ShortcutCard from '/@/components/ShortcutCard/index.vue';

const { t } = useI18n();
const { themeConfig } = storeToRefs(useThemeConfig());
const { favoriteRoutes, favoritesEdited } = storeToRefs(useTagsViewRoutes());
const { routesList, recentPaths } = storeToRefs(useRoutesList());
const title = (item: RouteItem) => t(String(item.meta?.title || item.name));
const editing = ref(false);
const draft = ref<string[]>([]);
const defaults = ['/admin/system/user/index', '/admin/system/role/index', '/admin/log/index', '/admin/file/index', '/tools/job-manage/index'];

const collectMenus = (routes: RouteItem[]): RouteItem[] =>
  routes.flatMap((item) => {
    if (item.meta?.isHide || item.path === '/home' || item.meta?.isDynamic || item.meta?.isLink) return [];
    return item.children?.length ? collectMenus(item.children) : [item];
  });
const menus = computed(() => collectMenus(routesList.value));
const byPath = computed(() => new Map(menus.value.map((item) => [item.path, item])));
const resolvePaths = (paths: string[]) => paths.map((path) => byPath.value.get(path)).filter((item): item is RouteItem => !!item);
const recent = computed(() => resolvePaths(recentPaths.value));
const shortcuts = computed(() => {
  const saved = resolvePaths(favoriteRoutes.value.map((item) => item.path));
  if (saved.length || favoritesEdited.value) return saved;
  const allowed = resolvePaths(defaults);
  return (allowed.length ? allowed : menus.value).slice(0, Math.min(5, themeConfig.value.quickLinkNum));
});
const edit = () => {
  draft.value = shortcuts.value.map((item) => item.path);
  editing.value = true;
};
const save = () => {
  favoritesEdited.value = true;
  favoriteRoutes.value = resolvePaths(draft.value).map(({ path, name, meta }) => ({ path, name, meta }));
  editing.value = false;
};
</script>

<style scoped>
.shortcuts {
  display: grid;
  gap: 10px;
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 150px), 1fr));
}
</style>
