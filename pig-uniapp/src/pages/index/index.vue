<script setup lang="ts">
import { onLoad } from '@dcloudio/uni-app';
import { $u, useTheme } from 'uview-pro';
import { computed } from 'vue';
import { useSessionStore } from '../../store/session';

const session = useSessionStore();
const { cssVars } = useTheme();
const cssVarsStyle = computed(() => $u.toStyle(cssVars.value));

onLoad(async () => {
  await session.load();
  // #ifdef H5
  const url = new URL(window.location.href);
  if (url.searchParams.get('login') === 'failed') {
    session.error = '登录未完成，请重试';
    url.searchParams.delete('login');
    window.history.replaceState(window.history.state, '', url);
  }
  // #endif
});

function authorizeMini(event: { detail: { code?: string } }) {
  void session.authorizeMini(event.detail.code);
}
</script>

<template>
  <view class="account-page px-5 py-8" :style="cssVarsStyle">
    <view class="account-panel mx-auto max-w-md" :aria-busy="session.busy">
      <text class="block text-xl font-semibold" role="heading" aria-level="1">{{ session.user ? '我的账号' : '登录' }}</text>
      <view v-if="session.user" class="my-6">
        <text class="block text-lg font-medium">{{ session.user.nickname || session.user.username }}</text>
        <text v-if="session.user.nickname && session.user.nickname !== session.user.username" class="account-name">{{ session.user.username }}</text>
      </view>
      <text v-if="session.error" class="account-error" role="status">{{ session.error }}</text>
      <template v-if="session.user || session.canRetry">
        <!-- #ifdef H5 -->
        <component
          is="button"
          type="button"
          class="account-action secondary"
          :disabled="session.busy"
          @click="session.user ? session.signOut() : session.load()"
        >
          {{ session.user ? '退出登录' : '重试' }}
        </component>
        <!-- #endif -->
        <!-- #ifdef MP-WEIXIN -->
        <view class="mt-5">
          <u-button plain :disabled="session.busy" @click="session.user ? session.signOut() : session.load()">
            {{ session.user ? '退出登录' : '重试' }}
          </u-button>
        </view>
        <!-- #endif -->
      </template>
      <template v-else>
        <!-- #ifdef H5 -->
        <a v-if="!session.busy" class="account-action primary" href="/admin/mobile-auth/h5/login">使用 Pig 账号登录</a>
        <!-- #endif -->
        <!-- #ifdef MP-WEIXIN -->
        <view class="mt-5">
          <u-button type="primary" :disabled="session.busy" open-type="getPhoneNumber" @getphonenumber="authorizeMini">手机号授权登录</u-button>
        </view>
        <!-- #endif -->
      </template>
    </view>
  </view>
</template>

<style scoped lang="scss">
.account-page {
  min-height: calc(100vh - var(--window-top, 0px));
  background: $u-bg-color;
  color: $u-main-color;
}

.account-panel {
  padding: 24px;
  background: $u-bg-white;
  border: 1px solid $u-divider-color;
  border-radius: 16px;
}

.account-name {
  display: block;
  margin-top: 4px;
  color: $u-content-color;
}

.account-error {
  display: block;
  margin-top: 16px;
  color: $u-type-error;
  font-size: 14px;
}

.account-action {
  display: block;
  box-sizing: border-box;
  width: 100%;
  min-height: 44px;
  margin-top: 20px;
  padding: 8px 16px;
  border: 1px solid transparent;
  border-radius: 8px;
  font-size: 16px;
  line-height: 26px;
  text-align: center;
  text-decoration: none;
  cursor: pointer;
}

.account-action::after {
  border: 0;
}

.account-action:focus-visible {
  outline: 2px solid $u-type-primary;
  outline-offset: 3px;
}

.primary {
  background: $u-type-primary;
  color: $u-white-color;
}

.secondary {
  border-color: $u-border-color;
  background: $u-bg-white;
  color: $u-main-color;
}
</style>
