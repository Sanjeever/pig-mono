module.exports = {
  root: true,
  parser: 'vue-eslint-parser',
  parserOptions: {
    ecmaVersion: 12,
    parser: '@typescript-eslint/parser',
    sourceType: 'module',
  },
  extends: ['plugin:vue/vue3-essential', 'plugin:vue/essential'],
  plugins: ['@typescript-eslint'],
  // 保留 Vue 专用规则，以及依赖模板引用的脚本变量检查。
  rules: {
    '@typescript-eslint/no-unused-vars': 'error',
    'vue/comment-directive': 'off',
    'vue/multi-word-component-names': 'off',
    'vue/no-arrow-functions-in-watch': 'off',
    'vue/no-deprecated-v-on-native-modifier': 'off',
    'vue/no-multiple-template-root': 'off',
    'vue/no-mutating-props': 'off',
    'vue/no-parsing-error': 'off',
    'vue/no-template-key': 'off',
    'vue/no-v-model-argument': 'off',
  },
};
