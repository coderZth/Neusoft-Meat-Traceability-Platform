import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './style.css'
import App from './App.vue'
import router from './router'

document.documentElement.classList.toggle('theme-dark', localStorage.getItem('nfts_dark_mode') !== 'false')

createApp(App).use(createPinia()).use(router).use(ElementPlus).mount('#app')
