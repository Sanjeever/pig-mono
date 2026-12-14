import { createPinia } from 'pinia';
import uViewPro from 'uview-pro';
import { createSSRApp } from 'vue';
import App from './App.vue';
import 'virtual:uno.css';

export function createApp() {
  const app = createSSRApp(App);
  app.use(createPinia());
  app.use(uViewPro, {
    theme: {
      primary: '#1749b3',
      error: '#9f2424',
      mainColor: '#18212e',
      contentColor: '#536276',
      borderColor: '#c7cfdb',
      dividerColor: '#e1e5eb',
      bgColor: '#f5f6f8',
    },
  });
  return { app };
}
