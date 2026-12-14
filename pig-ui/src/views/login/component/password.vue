<template>
  <el-form
    size="large"
    class="login-content-form"
    ref="loginFormRef"
    :rules="loginRules"
    :model="state.ruleForm"
    @submit.prevent="handleVerify"
    style="font-family: 'IBM Plex Sans', system-ui, -apple-system, sans-serif"
  >
    <!-- 用户名输入框 -->
    <el-form-item class="mb-6 login-animation1" prop="username">
      <el-input
        text
        :placeholder="$t('password.accountPlaceholder1')"
        v-model="state.ruleForm.username"
        clearable
        autocomplete="username"
        class="transition-all duration-200 rounded-md login-input h-11"
      >
        <template #prefix>
          <el-icon class="text-gray-400 el-input__icon dark:text-slate-500">
            <ele-User />
          </el-icon>
        </template>
      </el-input>
    </el-form-item>

    <!-- 密码输入框 -->
    <el-form-item class="mb-6 login-animation2" prop="password">
      <el-input
        :type="state.isShowPassword ? 'text' : 'password'"
        :placeholder="$t('password.accountPlaceholder2')"
        v-model="state.ruleForm.password"
        class="transition-all duration-200 rounded-md login-input h-11"
        autocomplete="current-password"
      >
        <template #prefix>
          <el-icon class="text-gray-400 el-input__icon dark:text-slate-500">
            <ele-Unlock />
          </el-icon>
        </template>
        <template #suffix>
          <i
            class="text-gray-400 transition-colors duration-200 cursor-pointer iconfont el-input__icon login-content-password dark:text-slate-500 hover:text-gray-600 dark:hover:text-slate-300"
            :class="state.isShowPassword ? 'icon-yincangmima' : 'icon-xianshimima'"
            @click="state.isShowPassword = !state.isShowPassword"
          >
          </i>
        </template>
      </el-input>
    </el-form-item>

    <!-- 验证码输入框（条件渲染） -->
    <el-form-item class="mb-6 login-animation2" prop="code" v-if="verifyImageEnable">
      <div class="flex w-full gap-3">
        <el-input
          name="code"
          maxlength="4"
          inputmode="numeric"
          :aria-label="$t('verify.answer')"
          :placeholder="$t('mobile.placeholder2')"
          v-model="state.ruleForm.code"
          clearable
          autocomplete="off"
          class="flex-1 transition-all duration-200 rounded-md login-input h-11"
        >
          <template #prefix>
            <el-icon class="text-gray-400 el-input__icon dark:text-slate-500">
              <ele-Position />
            </el-icon>
          </template>
        </el-input>
        <button type="button" :aria-label="$t('verify.refresh')" @click="getVerifyImageCode">
          <img :src="imgSrc" class="captcha-img w-[120px] h-11 rounded-md object-cover" :alt="$t('verify.challenge')" />
        </button>
      </div>
    </el-form-item>

    <!-- 登录按钮 -->
    <el-form-item class="mb-6 login-animation4">
      <el-button
        type="primary"
        native-type="submit"
        class="login-btn w-full h-11 rounded-md font-medium text-[15px] transition-all duration-200"
        v-waves
        :loading="loading"
      >
        <span class="font-semibold tracking-wide">{{ $t('password.accountBtnText') }}</span>
      </el-button>
    </el-form-item>

    <!-- 底部链接：找回密码 | 验证码登录 | 注册账号 -->
    <div class="flex items-center justify-center gap-3 mb-3 text-[13px]">
      <template v-if="siteConfig.resetPassword">
        <a
          href="#"
          class="text-gray-500 transition-all duration-200 login-link dark:text-slate-400"
          @click.prevent="emit('change', LoginTypeEnum.FORGET)"
        >
          {{ $t('password.forgetPassword') }}
        </a>
      </template>
      <template v-if="siteConfig.smsLoginEnable">
        <span class="text-gray-300 dark:text-slate-600">|</span>
        <a
          href="#"
          class="text-gray-500 transition-all duration-200 login-link dark:text-slate-400"
          @click.prevent="emit('change', LoginTypeEnum.MOBILE)"
        >
          {{ $t('password.mobileLogin') }}
        </a>
      </template>
      <template v-if="autoRegisterEnable">
        <span class="text-gray-300 dark:text-slate-600">|</span>
        <a
          href="#"
          class="text-gray-500 transition-all duration-200 login-link dark:text-slate-400"
          @click.prevent="emit('change', LoginTypeEnum.REGISTER)"
        >
          {{ $t('password.createAccount') }}
        </a>
      </template>
    </div>

    <!-- 服务协议提示 -->
    <div v-if="siteConfig.privacyTip" class="flex items-center justify-center">
      <span class="text-xs leading-relaxed text-center text-[var(--next-text-color-secondary)] dark:text-slate-300" v-html="privacyTip"> </span>
    </div>
  </el-form>
</template>

<script setup lang="ts" name="password">
import { useUserInfo } from '/@/stores/userInfo';
import { useI18n } from 'vue-i18n';
import { generateUUID } from '/@/utils/other';
import { LoginErrorEnum, LoginTypeEnum } from '/@/api/login';
import loginZh from '/@/i18n/pages/login/zh-cn';

// 使用国际化插件
const { t } = useI18n();

import { useSiteConfig, CaptchaType } from '/@/stores/siteConfig';
const { siteConfig } = storeToRefs(useSiteConfig());

// 仅翻译默认协议文本，保留站点配置的链接、样式及自定义内容。
const privacyTip = computed(() => {
  const template = document.createElement('template');
  template.innerHTML = siteConfig.value.privacyTip || '';
  const keys = ['agreement', 'serviceAgreement', 'and', 'privacyPolicy'] as const;
  const translations = new Map(keys.map((key) => [loginZh.password[key], t(`password.${key}`)]));
  const walker = document.createTreeWalker(template.content, NodeFilter.SHOW_TEXT);
  let node = walker.nextNode();
  while (node) {
    const text = node.textContent || '';
    const translated = translations.get(text.trim());
    if (translated && !node.parentElement?.closest('script, style')) {
      node.textContent = text.replace(text.trim(), () => translated);
    }
    node = walker.nextNode();
  }
  return template.innerHTML;
});

// 定义变量内容
const autoRegisterEnable = computed(() => siteConfig.value.registerEnable);
const emit = defineEmits(['signInSuccess', 'change']); // 声明事件名称
const loginFormRef = ref(); // 定义LoginForm表单引用
const loading = ref(false); // 定义是否正在登录中

const previewUserName = import.meta.env.VITE_PREVIEW_USERNAME; // 演示环境用户名
const previewPassword = import.meta.env.VITE_PREVIEW_PASSWORD; // 演示环境密码

const state = reactive({
  isShowPassword: false, // 是否显示密码
  ruleForm: {
    // 表单数据
    username: previewUserName, // 用户名
    password: previewPassword, // 密码
    code: '', // 验证码
    randomStr: '', // 验证码随机数
  },
});

const loginRules = reactive({
  username: [{ required: true, trigger: 'blur', message: t('password.accountPlaceholder1') }], // 用户名校验规则
  password: [{ required: true, trigger: 'blur', message: t('password.accountPlaceholder2') }], // 密码校验规则
  code: [{ required: true, trigger: 'blur', message: t('password.imageCodeTip') }],
});

const verifyImageEnable = computed(() => siteConfig.value.captchaType !== CaptchaType.None);
const imgSrc = ref('');

/**
 * 获取图形验证码
 * @description 生成随机字符串并获取图形验证码图片
 */
const getVerifyImageCode = () => {
  state.ruleForm.code = '';
  state.ruleForm.randomStr = generateUUID();
  imgSrc.value = `/admin/code/image?randomStr=${state.ruleForm.randomStr}`;
};

const handleVerify = async () => {
  if (loading.value) return;

  const valid = await loginFormRef.value.validate().catch(() => false);
  if (!valid || loading.value) return;

  loading.value = true; // 正在登录中
  try {
    await useUserInfo().login(state.ruleForm); // 调用登录方法
    emit('signInSuccess'); // 触发事件
  } catch (err: any) {
    if (err?.data === LoginErrorEnum.CREDENTIALS_EXPIRED) {
      emit('change', LoginTypeEnum.EXPIRE, state.ruleForm.username); // 触发修改密码
    } else if (verifyImageEnable.value) {
      getVerifyImageCode();
    }
  } finally {
    loading.value = false;
  }
};

watch(
  verifyImageEnable,
  (enabled) => {
    if (enabled) getVerifyImageCode();
  },
  { immediate: true }
);
</script>
