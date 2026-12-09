import Uni from '@uni-helper/plugin-uni';
import UniManifest from '@uni-helper/vite-plugin-uni-manifest';
import UniPages from '@uni-helper/vite-plugin-uni-pages';
import UnoCSS from 'unocss/vite';
import { defineConfig, loadEnv } from 'vite';

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd());
  return {
    base: '/mobile/',
    plugins: [UniManifest(), UniPages({ dts: 'src/types/uni-pages.d.ts' }), Uni(), UnoCSS()],
    server: {
      port: 9000,
      proxy: { '/admin': { target: env.VITE_BACKEND_URL || 'http://localhost:9999' } },
    },
  };
});
