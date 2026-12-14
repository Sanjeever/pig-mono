import { defineUniPages } from '@uni-helper/vite-plugin-uni-pages';

export default defineUniPages({
  easycom: {
    autoscan: true,
    custom: { '^u-(.*)': 'uview-pro/components/u-$1/u-$1.vue' },
  },
  globalStyle: {
    navigationBarTitleText: 'Pig 移动端',
    navigationBarBackgroundColor: '#ffffff',
    navigationBarTextStyle: 'black',
    backgroundColor: '#f5f6f8',
  },
});
