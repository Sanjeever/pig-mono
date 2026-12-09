<template>
  <el-button v-waves v-bind="attrs" :loading="counting" :disabled="counting" @click="handleClick">
    <span class="font-semibold">{{ buttonText }}</span>
  </el-button>

  <MathCaptcha
    ref="mathRef"
    :placeholder="t('mobile.placeholder2')"
    :emptyMessage="codeRequiredText"
    :loading="sending"
    @success="handleMathSuccess"
  />
</template>

<script setup lang="ts" name="SmsCodeButton">
import { sendMobileCode } from '/@/api/login';
import { useMessage } from '/@/hooks/message';
import { CaptchaType } from '/@/stores/siteConfig';
import MathCaptcha from '/@/components/Verifition/MathCaptcha.vue';
import { useIntervalFn } from '@vueuse/core';
import { useI18n } from 'vue-i18n';

defineOptions({
  inheritAttrs: false,
});

const props = withDefaults(
  defineProps<{
    mobile?: string;
    registered?: boolean;
    textKey?: string;
    validate: () => Promise<unknown> | unknown;
  }>(),
  {
    registered: true,
    textKey: 'mobile',
  }
);

const { t } = useI18n();
const attrs = useAttrs();
const mathRef = ref();
const sending = ref(false);
const counting = ref(false);
const countSeconds = ref(60);

const codeText = computed(() => t(`${props.textKey}.codeText`));
const secondsText = computed(() => t(`${props.textKey}.seconds`));
const sendSuccessText = computed(() => t(`${props.textKey}.sendSuccess`));
const sendFailedText = computed(() => t(`${props.textKey}.sendFailed`));
const codeRequiredText = computed(() => t(`${props.textKey}.codeRequired`));
const buttonText = computed(() => (counting.value ? `${countSeconds.value}${secondsText.value}` : codeText.value));

const { pause, resume } = useIntervalFn(
  () => {
    countSeconds.value--;
    if (countSeconds.value === 0) {
      resetCountdown();
    }
  },
  1000,
  { immediate: false }
);

const resetCountdown = () => {
  pause();
  countSeconds.value = 60;
  counting.value = false;
};

const startCountdown = () => {
  countSeconds.value = 60;
  counting.value = true;
  resume();
};

const sendCode = async (captchaVerification: string) => {
  if (!props.mobile) return;

  try {
    sending.value = true;
    const { msg, ok } = await sendMobileCode({
      mobile: props.mobile,
      registered: props.registered,
      captchaType: CaptchaType.Math,
      captchaVerification,
    });
    if (ok) {
      useMessage().success(sendSuccessText.value);
      mathRef.value?.close();
      startCountdown();
    } else {
      useMessage().error(msg || sendFailedText.value);
      mathRef.value?.refresh();
    }
  } catch (error: any) {
    const errorMsg = error?.msg || error?.message || sendFailedText.value;
    useMessage().error(errorMsg);
    mathRef.value?.refresh();
  } finally {
    sending.value = false;
  }
};

const handleMathSuccess = async (params: { captchaVerification: string }) => {
  await sendCode(params.captchaVerification);
};

const handleClick = async () => {
  if (counting.value || sending.value) return;

  try {
    await props.validate();
    mathRef.value?.show();
  } catch (error) {
    // 表单项会展示自身校验错误。
  }
};
</script>
