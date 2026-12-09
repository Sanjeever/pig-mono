import { existsSync, writeFileSync } from 'node:fs';

// uni CLI 在加载 Vite 插件前读取 manifest。正式配置由插件生成。
const manifest = new URL('../src/manifest.json', import.meta.url);
if (!existsSync(manifest)) {
  writeFileSync(manifest, '{}\n', { flag: 'wx' });
}
