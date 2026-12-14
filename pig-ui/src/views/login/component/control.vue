<template>
  <div class="flex items-center space-x-2">
    <!-- 语言切换 -->
    <el-dropdown v-if="isI18nEnabled" trigger="click" @command="onLanguageChange">
      <div
        class="flex items-center justify-center transition-colors rounded-lg cursor-pointer w-9 h-9 backdrop-blur-sm bg-white/80 dark:bg-slate-800/80 hover:bg-gray-100 dark:hover:bg-slate-700"
      >
        <i
          class="text-lg text-gray-600 dark:text-slate-300 iconfont"
          :class="state.disabledI18n === 'en' ? 'icon-fuhao-yingwen' : 'icon-fuhao-zhongwen'"
        ></i>
      </div>
      <template #dropdown>
        <el-dropdown-menu>
          <el-dropdown-item command="zh-cn" :disabled="state.disabledI18n === 'zh-cn'">简体中文</el-dropdown-item>
          <el-dropdown-item command="en" :disabled="state.disabledI18n === 'en'">English</el-dropdown-item>
        </el-dropdown-menu>
      </template>
    </el-dropdown>

    <!-- 主题切换 -->
    <el-dropdown v-if="isDarkModeEnabled" trigger="click" @command="onThemeChange">
      <button type="button" class="w-9 h-9 flex items-center justify-center rounded-md" :aria-label="t('control.appearance')">
        <el-icon :size="18"
          ><ele-Monitor v-if="themeConfig.colorMode === 'system'" /><ele-Moon v-else-if="themeConfig.isDark" /><ele-Sunny v-else
        /></el-icon>
      </button>
      <template #dropdown>
        <el-dropdown-menu>
          <el-dropdown-item v-for="mode in ['system', 'light', 'dark']" :key="mode" :command="mode" :disabled="themeConfig.colorMode === mode">{{
            t('control.' + mode)
          }}</el-dropdown-item>
        </el-dropdown-menu>
      </template>
    </el-dropdown>
  </div>
</template>

<script setup lang="ts" name="loginControl">
import { useThemeConfig } from '/@/stores/themeConfig';
import { useI18n } from 'vue-i18n';
import { Local } from '/@/utils/storage';
import other from '/@/utils/other';

// 定义变量内容
const storesThemeConfig = useThemeConfig();
const { themeConfig } = storeToRefs(storesThemeConfig);
const { locale, t } = useI18n();

// 语言切换状态
const state = reactive({
  disabledI18n: Local.get('themeConfig')?.globalI18n || 'zh-cn',
});

// 环境变量控制功能开关
import { useSiteConfig } from '/@/stores/siteConfig';
const { siteConfig } = storeToRefs(useSiteConfig());

const isI18nEnabled = computed(() => siteConfig.value.i18nEnable);
const isDarkModeEnabled = computed(() => siteConfig.value.darkModeEnable);

// 语言切换处理
const onLanguageChange = (lang: string) => {
  Local.remove('themeConfig');
  themeConfig.value.globalI18n = lang;
  Local.set('themeConfig', themeConfig.value);
  locale.value = lang;
  state.disabledI18n = lang;
  other.useTitle();
};

const onThemeChange = (mode: 'system' | 'dark' | 'light') => {
  themeConfig.value.colorMode = mode;
  Local.set('themeConfig', themeConfig.value);
};

// 在 script setup 中添加
const initLanguage = () => {
  if (!isI18nEnabled.value) return; // 如果未启用多语言，直接返回

  if (Local.get('themeConfig')) {
    state.disabledI18n = Local.get('themeConfig').globalI18n;
    // 确保 i18n locale 与存储的语言保持一致

    locale.value = state.disabledI18n;
  } else {
    // 如果没有存储的主题配置，设置默认语言
    state.disabledI18n = 'zh-cn';
    locale.value = 'zh-cn';
    // 保存默认配置
    themeConfig.value.globalI18n = 'zh-cn';
    Local.set('themeConfig', themeConfig.value);
  }
  // 更新页面标题
  other.useTitle();
};

// 修改 onMounted 钩子
onMounted(() => {
  initLanguage();
});
</script>

<style lang="scss" scoped>
/* 语言图标样式 */
.iconfont {
  font-size: 1.125rem;
}
</style>
