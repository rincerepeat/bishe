<template>
  <div class="app-layout">
    <header class="app-header">
      <div class="header-brand">
        <span class="brand-mark" aria-hidden="true" />
        <div class="brand-text">
          <span class="brand-title">沉浸式本地生活</span>
          <span class="brand-sub">UGC 互动平台</span>
        </div>
      </div>
      <div class="header-user">
        <span class="user-name">{{ currentUser?.username }}</span>
        <span v-if="isAdmin" class="role-tag">管理员</span>
        <button type="button" class="btn-logout" @click="onLogout">退出</button>
      </div>
    </header>
    <div class="layout-body">
      <aside class="app-aside">
        <nav class="aside-nav" aria-label="主导航">
          <router-link
            v-for="item in baseNav"
            :key="item.to"
            :to="item.to"
            class="nav-item"
            :class="{ 'nav-item-active': navActive(item.to) }"
          >
            {{ item.label }}
          </router-link>
          <router-link
            v-if="isAdmin"
            to="/user-management"
            class="nav-item nav-item-admin"
            :class="{ 'nav-item-active': navActive('/user-management') }"
          >
            社区管理
          </router-link>
        </nav>
      </aside>
      <main class="app-main">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { userApi } from '@/config/ugc-api'

interface CurrentUser {
  id: string
  username: string
  role?: string
}

const route = useRoute()
const router = useRouter()
const currentUser = ref<CurrentUser | null>(null)

function navActive(path: string) {
  if (path === '/') return route.path === '/'
  return route.path === path
}

const isAdmin = computed(() => currentUser.value?.role === 'admin')

const baseNav = [
  { to: '/', label: '首页' },
  { to: '/tell-me', label: 'AI 对话' },
  { to: '/ai-agent', label: 'AI 智能体' },
  { to: '/content-generation', label: '内容创作' },
  { to: '/content-consumption', label: '探索发现' },
  { to: '/local-services', label: '本地生活' }
]

onMounted(async () => {
  try {
    const r = await userApi.getCurrentUser()
    const u = r.data?.data as CurrentUser | undefined
    if (u?.id) currentUser.value = u
  } catch {
    currentUser.value = null
  }
})

const onLogout = async () => {
  try {
    await userApi.logout()
  } catch {
    /* ignore */
  }
  currentUser.value = null
  router.replace('/login')
}
</script>

<style scoped>
.app-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--layout-bg, #0f1419);
  color: var(--text-primary, #e2e8f0);
}

.app-header {
  flex-shrink: 0;
  height: 56px;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid rgba(148, 163, 184, 0.15);
  background: rgba(15, 23, 42, 0.85);
  backdrop-filter: blur(12px);
}

.header-brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-mark {
  width: 10px;
  height: 32px;
  border-radius: 4px;
  background: linear-gradient(180deg, #ff6b9d, #6366f1);
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.brand-title {
  font-size: 15px;
  font-weight: 700;
  color: #f8fafc;
}

.brand-sub {
  font-size: 11px;
  color: #94a3b8;
  letter-spacing: 0.08em;
}

.header-user {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-name {
  font-size: 14px;
  color: #cbd5e1;
}

.role-tag {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 6px;
  background: rgba(16, 185, 129, 0.2);
  color: #6ee7b7;
}

.btn-logout {
  padding: 6px 14px;
  border-radius: 8px;
  border: 1px solid rgba(148, 163, 184, 0.25);
  background: rgba(30, 41, 59, 0.6);
  color: #e2e8f0;
  font-size: 13px;
  cursor: pointer;
}

.btn-logout:hover {
  border-color: rgba(255, 107, 157, 0.4);
  color: #fff;
}

.layout-body {
  flex: 1;
  display: flex;
  min-height: 0;
}

.app-aside {
  width: 220px;
  flex-shrink: 0;
  border-right: 1px solid rgba(148, 163, 184, 0.12);
  background: rgba(15, 23, 42, 0.5);
  padding: 16px 0;
}

.aside-nav {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 0 12px;
}

.nav-item {
  display: block;
  padding: 10px 14px;
  border-radius: 10px;
  font-size: 14px;
  color: #94a3b8;
  text-decoration: none;
  transition: background 0.15s, color 0.15s;
}

.nav-item:hover {
  color: #e2e8f0;
  background: rgba(255, 255, 255, 0.05);
}

.nav-item-active {
  color: #fff !important;
  background: rgba(255, 107, 157, 0.18) !important;
  border-left: 3px solid #ff6b9d;
  padding-left: 11px;
}

.nav-item-admin {
  margin-top: 12px;
  padding-top: 16px;
  border-top: 1px solid rgba(148, 163, 184, 0.12);
  color: #a7f3d0;
}

.nav-item-admin:hover {
  color: #d1fae5;
}

.nav-item-admin.nav-item-active {
  border-left-color: #34d399;
}

.app-main {
  flex: 1;
  min-width: 0;
  overflow: auto;
  background: linear-gradient(160deg, #0f1419 0%, #1a1f2e 100%);
}

@media (max-width: 768px) {
  .app-aside {
    width: 100%;
    border-right: none;
    border-bottom: 1px solid rgba(148, 163, 184, 0.12);
    padding: 10px 0;
  }

  .layout-body {
    flex-direction: column;
  }

  .aside-nav {
    flex-direction: row;
    flex-wrap: wrap;
    gap: 8px;
    padding: 0 12px 8px;
  }

  .nav-item {
    padding: 8px 12px;
    font-size: 13px;
  }

  .nav-item-active {
    border-left: none;
    padding-left: 12px;
    border-bottom: 2px solid #ff6b9d;
  }

  .nav-item-admin {
    margin-top: 0;
    padding-top: 8px;
    border-top: none;
  }

  .header-brand .brand-sub {
    display: none;
  }
}
</style>
