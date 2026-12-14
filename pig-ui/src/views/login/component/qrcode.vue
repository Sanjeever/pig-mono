<template>
  <el-popover trigger="click" placement="bottom-end" :width="176">
    <template #reference>
      <el-button text icon="Iphone">{{ t('scan.wechatApp') }}</el-button>
    </template>
    <img class="w-full bg-white p-1" :src="qrCodeSrc" :alt="t('scan.wechatApp')" />
  </el-popover>
</template>

<script setup lang="ts" name="loginQrcode">
import { useThemeConfig } from '/@/stores/themeConfig';
import { useI18n } from 'vue-i18n';
import miniQr from '/@/assets/login/mini_qr.png';

// 定义变量内容
const storesThemeConfig = useThemeConfig();
const { themeConfig } = storeToRefs(storesThemeConfig);
const { t } = useI18n();
const qrCodeSrc = computed(() => themeConfig.value.miniQr || miniQr);
</script>
