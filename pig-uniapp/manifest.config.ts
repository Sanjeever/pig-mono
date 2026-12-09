import { defineManifestConfig } from '@uni-helper/vite-plugin-uni-manifest';
import { loadEnv } from 'vite';

const modeIndex = process.argv.indexOf('--mode');
const mode = modeIndex === -1 ? (process.argv.includes('build') ? 'production' : 'development') : process.argv[modeIndex + 1];
const { VITE_WX_APP_ID } = loadEnv(mode, process.cwd());

export default defineManifestConfig({
  name: 'Pig 移动端',
  appid: '',
  description: '',
  versionName: '1.0.0',
  versionCode: '100',
  vueVersion: '3',
  h5: { router: { mode: 'hash', base: '/mobile/' } },
  'mp-weixin': { appid: VITE_WX_APP_ID || '', usingComponents: true },
  uniStatistics: { enable: false },
});
