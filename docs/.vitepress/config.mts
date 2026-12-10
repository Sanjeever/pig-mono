import { posix } from 'node:path';
import { slug } from 'github-slugger';
import { defineConfig } from 'vitepress';
import { withMermaid } from 'vitepress-plugin-mermaid';

const repository = 'https://github.com/Sanjeever/pig-mono';
const base = '/pig-mono/';

export default withMermaid(
  defineConfig({
    base,
    lang: 'zh-CN',
    title: 'PIG 模块化单体',
    description: 'PIG 模块化单体的入门、二次开发和部署文档',
    head: [['link', { rel: 'icon', href: `${base}favicon.ico` }]],
    srcExclude: ['plans/**'],
    rewrites: { 'README.md': 'index.md' },
    mermaid: { securityLevel: 'strict' },
    markdown: {
      anchor: { slugify: (heading) => slug(heading.trim()) },
      config(markdown) {
        markdown.core.ruler.after('inline', 'repository-links', ({ tokens, env }) => {
          for (const token of tokens) {
            for (const child of token.children ?? []) {
              if (child.type !== 'link_open') continue;

              const href = child.attrGet('href');
              if (!href?.startsWith('../') || !env.relativePath) continue;

              const sourcePath = posix.join(posix.dirname(env.relativePath), href);
              // 保留 Markdown 中的仓库相对链接，站内阅读时跳转到 GitHub 源码。
              if (sourcePath.startsWith('../')) {
                const mode = sourcePath.endsWith('/') ? 'tree' : 'blob';
                child.attrSet('href', `${repository}/${mode}/main/${sourcePath.slice(3)}`);
              } else if (sourcePath === 'README.md') {
                child.attrSet('href', '/index.md');
              }
            }
          }
        });
      },
    },
    themeConfig: {
      nav: [
        { text: '文档总览', link: '/' },
        { text: '快速开始', link: '/guide/quick-start' },
        { text: '部署指南', link: '/guide/deployment' },
      ],
      sidebar: [
        {
          text: '入门',
          items: [
            { text: '文档总览', link: '/' },
            { text: '快速开始', link: '/guide/quick-start' },
            { text: '本地开发', link: '/guide/local-development' },
          ],
        },
        {
          text: '开发指南',
          items: [
            { text: '二次开发（上）：后端模块', link: '/guide/backend-module' },
            { text: '二次开发（下）：前端页面与权限', link: '/guide/frontend-page' },
            { text: '开发约定', link: '/guide/conventions' },
            { text: '品牌替换', link: '/guide/rebranding' },
            { text: '移动端', link: '/guide/mobile' },
          ],
        },
        {
          text: '运维与速查',
          items: [
            { text: '部署指南', link: '/guide/deployment' },
            { text: '配置速查', link: '/reference/configuration' },
            { text: '常见问题', link: '/reference/troubleshooting' },
          ],
        },
      ],
      socialLinks: [{ icon: 'github', link: repository }],
      outline: { label: '本页目录', level: [2, 3] },
      docFooter: { prev: '上一篇', next: '下一篇' },
      darkModeSwitchLabel: '外观',
      lightModeSwitchTitle: '切换到浅色模式',
      darkModeSwitchTitle: '切换到深色模式',
      sidebarMenuLabel: '文档菜单',
      returnToTopLabel: '返回顶部',
      skipToContentLabel: '跳转到正文',
      search: {
        provider: 'local',
        options: {
          translations: {
            button: { buttonText: '搜索文档', buttonAriaLabel: '搜索文档' },
            modal: {
              displayDetails: '显示详细列表',
              resetButtonTitle: '清除搜索',
              backButtonTitle: '关闭搜索',
              noResultsText: '未找到结果',
              footer: {
                selectText: '打开',
                selectKeyAriaLabel: '回车键',
                navigateText: '切换',
                navigateUpKeyAriaLabel: '上方向键',
                navigateDownKeyAriaLabel: '下方向键',
                closeText: '关闭',
                closeKeyAriaLabel: 'Esc 键',
              },
            },
          },
          miniSearch: {
            options: {
              // VitePress 会把此函数序列化并在浏览器端执行。
              tokenize: (text) =>
                Array.from(new Intl.Segmenter('zh-CN', { granularity: 'word' }).segment(text))
                  .filter(({ isWordLike }) => isWordLike)
                  .map(({ segment }) => segment),
            },
          },
        },
      },
    },
  }),
);
