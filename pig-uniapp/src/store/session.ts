import { defineStore } from 'pinia';
import { ref } from 'vue';
import { loginMini, logout, RequestError } from '../api/request';
import { getCurrentUser, type CurrentUser } from '../api/user';

export const useSessionStore = defineStore('session', () => {
  const user = ref<CurrentUser>();
  const busy = ref(false);
  const error = ref('');
  const canRetry = ref(false);

  async function load() {
    await run(async () => {
      try {
        user.value = await getCurrentUser();
      } catch (cause) {
        if (!(cause instanceof RequestError) || ![401, 424].includes(cause.status)) throw cause;
        user.value = undefined;
      }
    }, true);
  }

  async function authorizeMini(code?: string) {
    if (!code) {
      error.value = '手机号授权未完成';
      return;
    }
    await run(async () => {
      await loginMini(code);
      canRetry.value = true;
      user.value = await getCurrentUser();
    });
  }

  async function signOut() {
    await run(async () => {
      await logout();
      user.value = undefined;
    });
  }

  async function run(operation: () => Promise<void>, retryLoad = false) {
    if (busy.value) return;
    busy.value = true;
    error.value = '';
    canRetry.value = false;
    try {
      await operation();
    } catch (cause) {
      error.value = cause instanceof Error ? cause.message : '请求失败，请重试';
      canRetry.value ||= retryLoad;
    } finally {
      busy.value = false;
    }
  }

  return { user, busy, error, canRetry, load, authorizeMini, signOut };
});
