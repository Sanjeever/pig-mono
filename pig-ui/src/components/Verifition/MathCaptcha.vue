<template>
  <el-dialog v-model="visible" width="360px" :title="t('verify.complete')" append-to-body destroy-on-close>
    <div class="flex gap-3">
      <el-input
        v-model="code"
        maxlength="4"
        inputmode="numeric"
        :aria-label="t('verify.answer')"
        :placeholder="placeholder"
        clearable
        autocomplete="off"
        @keyup.enter="handleConfirm"
      />
      <button type="button" class="shrink-0" :aria-label="t('verify.refresh')" @click="refresh">
        <img :src="imgSrc" class="w-[120px] h-11 rounded-md object-cover" :alt="t('verify.challenge')" />
      </button>
    </div>
    <template #footer>
      <el-button native-type="button" @click="close">{{ t('common.cancelButtonText') }}</el-button>
      <el-button native-type="button" type="primary" :loading="loading" @click="handleConfirm">{{ t('common.confirmButtonText') }}</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts" name="MathCaptcha">
import { useMessage } from '/@/hooks/message';
import { generateUUID } from '/@/utils/other';
import { useI18n } from 'vue-i18n';

const props = withDefaults(
  defineProps<{
    placeholder?: string;
    emptyMessage?: string;
    loading?: boolean;
  }>(),
  {
    placeholder: '',
    emptyMessage: '',
    loading: false,
  }
);

const emit = defineEmits<{
  (e: 'success', params: { captchaVerification: string }): void;
}>();

const { t } = useI18n();

const visible = ref(false);
const randomStr = ref('');
const code = ref('');
const imgSrc = ref('');

const refresh = (): void => {
  randomStr.value = generateUUID();
  code.value = '';
  imgSrc.value = `/admin/code/image?randomStr=${randomStr.value}`;
};

const show = (): void => {
  refresh();
  visible.value = true;
};

const close = (): void => {
  visible.value = false;
};

const handleConfirm = (): void => {
  if (props.loading) return;

  if (!code.value) {
    if (props.emptyMessage) {
      useMessage().error(props.emptyMessage);
    }
    return;
  }
  emit('success', { captchaVerification: `${randomStr.value}---${code.value}` });
};

defineExpose({
  show,
  close,
  refresh,
});
</script>
