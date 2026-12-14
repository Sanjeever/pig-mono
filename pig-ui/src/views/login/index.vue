<template>
  <div class="flex flex-col items-center h-full px-4 overflow-y-auto">
    <div class="flex items-center self-end gap-2 p-4">
      <Qrcode />
      <Control />
    </div>
    <main class="login-card my-auto w-full max-w-[420px] px-5 py-8 sm:p-10">
      <h1 class="flex items-center justify-center gap-3 mb-8 text-xl font-semibold">
        <img
          class="object-contain w-8 h-8"
          :class="{ 'dark:invert': logoError || logoSrc === logo }"
          :src="logoError ? logo : logoSrc"
          alt=""
          @error="logoError = true"
        />
        {{ siteConfig.title }}
      </h1>

      <!-- 登录表单组件 -->
      <div class="w-full">
        <register v-if="loginType === LoginTypeEnum.REGISTER && siteConfig.registerEnable" @change="changeLoginType" />
        <password v-if="loginType === LoginTypeEnum.PASSWORD" @signInSuccess="signInSuccess" @change="changeLoginType" />
        <mobile v-if="loginType === LoginTypeEnum.MOBILE && siteConfig.smsLoginEnable" @signInSuccess="signInSuccess" @change="changeLoginType" />
        <expire v-if="loginType === LoginTypeEnum.EXPIRE" :username="username" @change="changeLoginType" />
        <forget v-if="loginType === LoginTypeEnum.FORGET && siteConfig.resetPassword" @change="changeLoginType" />

        <!-- 社交登录（包含内置分割线） -->
        <social @signInSuccess="signInSuccess" v-if="siteConfig.socialLoginEnable" />
      </div>
    </main>
    <Footer />
  </div>
</template>

<script setup lang="ts" name="loginIndex">
import { NextLoading } from '/@/utils/loading';
import logo from '/@/assets/login/logo.svg';
import { useI18n } from 'vue-i18n';
import { useMessage } from '/@/hooks/message';
import { Session } from '/@/utils/storage';
import { initBackEndControlRoutes } from '/@/router/backEnd';
import { LoginTypeEnum } from '/@/api/login';
import { getHomePage } from '/@/api/admin/menu';

// 引入组件
const Password = defineAsyncComponent(() => import('./component/password.vue'));
const Mobile = defineAsyncComponent(() => import('./component/mobile.vue'));
const Social = defineAsyncComponent(() => import('./component/social.vue'));
const Register = defineAsyncComponent(() => import('./component/register.vue'));
const Expire = defineAsyncComponent(() => import('./component/expire.vue'));
const Forget = defineAsyncComponent(() => import('./component/forget.vue'));
const Control = defineAsyncComponent(() => import('./component/control.vue'));
const Qrcode = defineAsyncComponent(() => import('./component/qrcode.vue'));
const Footer = defineAsyncComponent(() => import('./component/footer.vue'));

// 定义变量内容
import { useSiteConfig } from '/@/stores/siteConfig';
const { siteConfig } = storeToRefs(useSiteConfig());
const { t } = useI18n();
const route = useRoute();
const router = useRouter();

// 登录方式
const loginType = ref(LoginTypeEnum.PASSWORD);
const logoError = ref(false);
const logoSrc = computed(() => siteConfig.value.logo || logo);
// 用户名
const username = ref('');

/**
 * 切换登录类型
 * @param type - 登录类型枚举值
 * @param name - 用户名（可选）
 */
const changeLoginType = (type: LoginTypeEnum, name?: string) => {
  loginType.value = type;
  if (name) {
    username.value = name;
  }
};

/**
 * 登录成功后的跳转处理事件
 */
const signInSuccess = async () => {
  try {
    const isNoPower = await initBackEndControlRoutes();

    if (isNoPower) {
      useMessage().warning(t('errors.unauthorized'));
      Session.clear();
      return;
    }

    // 确定跳转目标路径
    let targetPath: string | null = null;

    // 开启自定义首页功能时，尝试获取配置的首页
    if (import.meta.env.VITE_CUSTOM_HOMEPAGE_ENABLE === 'true') {
      try {
        const { data } = await getHomePage();
        if (data?.path) {
          targetPath = data.path;
        }
      } catch {
        // 获取失败，使用默认逻辑
      }
    }

    // 优先使用 redirect 参数，其次自定义首页，最后默认首页
    await router.push((route.query?.redirect as string) || targetPath || '/home');

    // 添加 loading，防止第一次进入界面时出现短暂空白
    NextLoading.start();
  } catch {
    useMessage().error(t('errors.networkError'));
  }
};

/**
 * 页面加载时初始化
 */
onMounted(() => {
  NextLoading.done();
});
</script>
