<template>
  <footer class="py-6 text-xs text-center text-[var(--next-text-color-secondary)]">
    <p v-if="siteConfig.footer && !siteConfig.footer.includes('京ICP备XXXXXXXX号')" v-html="siteConfig.footer"></p>
  </footer>
</template>

<script setup lang="ts">
import { useSiteConfig } from '/@/stores/siteConfig';

const { siteConfig } = storeToRefs(useSiteConfig());
</script>
