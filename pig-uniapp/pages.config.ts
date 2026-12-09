import { defineUniPages } from '@uni-helper/vite-plugin-uni-pages';

export default defineUniPages({
  easycom: {
    autoscan: true,
    custom: { '^wd-(.*)': '@wot-ui/ui/components/wd-$1/wd-$1.vue' },
  },
  globalStyle: {
    navigationBarTitleText: 'Pig 移动端',
    navigationBarBackgroundColor: '#ffffff',
    navigationBarTextStyle: 'black',
    backgroundColor: '#f5f6f8',
  },
});
