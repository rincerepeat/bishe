import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import App from './App.vue'
import AppLayout from './layouts/AppLayout.vue'
import Home from './views/Home.vue'
import TellMe from './views/TellMe.vue'
import AiAgent from './views/AiAgent.vue'
import ContentGenerationView from './views/ContentGenerationView.vue'
import ContentConsumptionView from './views/ContentConsumptionView.vue'
import LocalServicesView from './views/LocalServicesView.vue'
import UserManagementView from './views/UserManagementView.vue'
import AuthView from './views/AuthView.vue'
import { userApi } from './config/ugc-api'
import './style.css'

const routes = [
  { path: '/login', component: AuthView, meta: { public: true } },
  { path: '/register', component: AuthView, meta: { public: true } },
  {
    path: '/',
    component: AppLayout,
    children: [
      { path: '', component: Home },
      { path: 'tell-me', component: TellMe },
      { path: 'ai-agent', component: AiAgent },
      { path: 'content-generation', component: ContentGenerationView },
      { path: 'content-consumption', component: ContentConsumptionView },
      { path: 'local-services', component: LocalServicesView },
      { path: 'user-management', component: UserManagementView, meta: { requiresAdmin: true } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

type Me = { id?: string; role?: string }

async function fetchMe(): Promise<Me | null> {
  try {
    const res = await userApi.getCurrentUser()
    const u = res.data?.data as Me | undefined
    return u?.id ? u : null
  } catch {
    return null
  }
}

router.beforeEach(async (to, _from, next) => {
  const user = await fetchMe()

  if (to.meta.public) {
    if (user?.id && (to.path === '/login' || to.path === '/register')) {
      const r = to.query.redirect
      const target = typeof r === 'string' && r ? r : '/'
      next({ path: target, replace: true })
      return
    }
    next()
    return
  }

  if (!user?.id) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }

  const needsAdmin = to.matched.some((r) => r.meta.requiresAdmin)
  if (needsAdmin && user.role !== 'admin') {
    next({ path: '/', replace: true })
    return
  }

  next()
})

const app = createApp(App)
app.use(router)
app.mount('#app')
