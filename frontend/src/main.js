import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import '@/assets/css/global.css'
import {
  ArrowDown, Calendar, DataLine, Delete, Edit, Lock, Menu,
  Plus, Refresh, Search, User, UserFilled
} from '@element-plus/icons-vue'

const app = createApp(App)
const icons = { ArrowDown, Calendar, DataLine, Delete, Edit, Lock, Menu,
  Plus, Refresh, Search, User, UserFilled }
for (const [name, icon] of Object.entries(icons)) {
  app.component(name, icon)
}
app.use(router)
app.mount('#app')
