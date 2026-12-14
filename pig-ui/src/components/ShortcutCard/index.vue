<template>
  <router-link class="shortcut" :to="path">
    <SvgIcon :name="icon" :size="18" />
    <span>{{ $t(label) }}</span>
  </router-link>
</template>

<script setup lang="ts">
defineProps<{ path: string; icon?: string; label: string }>();
</script>

<style scoped lang="scss">
.shortcut {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  border: 1px solid var(--next-border-color);
  border-radius: var(--border-radius-md);
  color: var(--next-text-color);
  transition: background-color var(--transition-fast);
  &:hover {
    background-color: var(--next-color-menu-hover);
  }
  span {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}
</style>
