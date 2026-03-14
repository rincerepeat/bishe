import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import App from './App.vue'
import Home from './views/Home.vue'
import TellMe from './views/TellMe.vue'
import AiAgent from './views/AiAgent.vue'
import ContentGenerationView from './views/ContentGenerationView.vue'
import ContentConsumptionView from './views/ContentConsumptionView.vue'
import LocalServicesView from './views/LocalServicesView.vue'
import UserManagementView from './views/UserManagementView.vue'
import './style.css'

const routes = [
  { path: '/', component: Home },
  { path: '/tell-me', component: TellMe },
  { path: '/ai-agent', component: AiAgent },
  { path: '/content-generation', component: ContentGenerationView },
  { path: '/content-consumption', component: ContentConsumptionView },
  { path: '/local-services', component: LocalServicesView },
  { path: '/user-management', component: UserManagementView }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

const app = createApp(App)
app.use(router)
app.mount('#app')
