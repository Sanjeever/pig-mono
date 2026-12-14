import Uni from '@uni-helper/plugin-uni';
import UniManifest from '@uni-helper/vite-plugin-uni-manifest';
import UniPages from '@uni-helper/vite-plugin-uni-pages';
import UnoCSS from 'unocss/vite';
import { defineConfig, loadEnv } from 'vite';

export default defineConfig(async ({ mode }) => {
  const env = loadEnv(mode, process.cwd());
  // uni-app 在 config 阶段缓存 easycom，需提前生成 pages.json。
  const pages = UniPages({ dts: 'src/types/uni-pages.d.ts' });
  await pages.prepare({ platformSuffix: false });
  return {
    base: '/mobile/',
    plugins: [UniManifest(), pages, Uni(), UnoCSS()],
    server: {
      port: 9000,
      proxy: { '/admin': { target: env.VITE_BACKEND_URL || 'http://localhost:9999' } },
    },
  };
});
