<script setup lang="ts">
import { onLoad } from '@dcloudio/uni-app';
// #ifdef MP-WEIXIN
import WdButton from '@wot-ui/ui/components/wd-button/wd-button.vue';
// #endif
import { useSessionStore } from '../../store/session';

const session = useSessionStore();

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
  <view class="mx-auto max-w-md px-5 py-8">
    <view class="account-panel" :aria-busy="session.busy">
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
          <WdButton block size="large" variant="plain" :disabled="session.busy" @click="session.user ? session.signOut() : session.load()">
            {{ session.user ? '退出登录' : '重试' }}
          </WdButton>
        </view>
        <!-- #endif -->
      </template>
      <template v-else>
        <!-- #ifdef H5 -->
        <a v-if="!session.busy" class="account-action primary" href="/admin/mobile-auth/h5/login">使用 Pig 账号登录</a>
        <!-- #endif -->
        <!-- #ifdef MP-WEIXIN -->
        <view class="mt-5">
          <WdButton block size="large" :disabled="session.busy" open-type="getPhoneNumber" @getphonenumber="authorizeMini">手机号授权登录</WdButton>
        </view>
        <!-- #endif -->
      </template>
    </view>
  </view>
</template>

<style scoped>
.account-panel {
  padding: 24px;
  background: #fff;
  border: 1px solid #e1e5eb;
  border-radius: 16px;
}

.account-name {
  display: block;
  margin-top: 4px;
  color: #536276;
}

.account-error {
  display: block;
  margin-top: 16px;
  color: #9f2424;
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
  outline: 2px solid #1749b3;
  outline-offset: 3px;
}

.primary {
  background: #1749b3;
  color: #fff;
}

.secondary {
  border-color: #c7cfdb;
  background: #fff;
  color: #18212e;
}
</style>
