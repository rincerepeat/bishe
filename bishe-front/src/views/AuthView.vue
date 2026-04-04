<template>
  <div class="auth-page">
    <VantaBirdsBackdrop />
    <div class="auth-shell">
      <div class="banner">
        <h1 class="banner-title">沉浸式本地生活</h1>
        <h2 class="banner-sub">
          IMMERSIVE&ensp;&ensp;LOCAL&ensp;&ensp;LIFE&ensp;&ensp;UGC
        </h2>
        <p class="banner-line">探索城市 · 分享生活 · 发现美好</p>
        <p class="banner-line muted">
          {{ isRegister ? '注册后即可登录使用全站功能' : '登录后即可使用全站功能' }}
        </p>
      </div>
      <div class="card">
        <div class="tabs" role="tablist">
          <button
            type="button"
            role="tab"
            :aria-selected="!isRegister"
            :class="{ active: !isRegister }"
            @click="goLogin"
          >
            登录
          </button>
          <button
            type="button"
            role="tab"
            :aria-selected="isRegister"
            :class="{ active: isRegister }"
            @click="goRegister"
          >
            注册
          </button>
        </div>

        <template v-if="!isRegister">
          <h2 class="card-heading">登录</h2>
          <p class="hint">进入「社区管理」需管理员账号。登录态无操作约 2 小时后失效。</p>
          <form @submit.prevent="onLogin">
            <label>
              <span>用户名</span>
              <input v-model.trim="loginUsername" type="text" autocomplete="username" required />
            </label>
            <label>
              <span>密码</span>
              <input v-model="loginPassword" type="password" autocomplete="current-password" required />
            </label>
            <p v-if="loginError" class="error">{{ loginError }}</p>
            <button type="submit" :disabled="loginLoading">{{ loginLoading ? '登录中…' : '登录' }}</button>
          </form>
        </template>

        <template v-else>
          <h2 class="card-heading">注册</h2>
          <p class="hint">注册成功后将自动登录。无操作约 2 小时后需重新登录。</p>
          <form @submit.prevent="onRegister">
            <label>
              <span>用户名</span>
              <input
                v-model.trim="regUsername"
                type="text"
                autocomplete="username"
                minlength="2"
                maxlength="32"
                required
              />
            </label>
            <label>
              <span>邮箱</span>
              <input v-model.trim="regEmail" type="email" autocomplete="email" required />
            </label>
            <label>
              <span>密码</span>
              <input
                v-model="regPassword"
                type="password"
                autocomplete="new-password"
                minlength="4"
                maxlength="64"
                required
              />
            </label>
            <label>
              <span>确认密码</span>
              <input v-model="regPassword2" type="password" autocomplete="new-password" minlength="4" required />
            </label>
            <p v-if="regError" class="error">{{ regError }}</p>
            <button type="submit" :disabled="regLoading">{{ regLoading ? '提交中…' : '注册' }}</button>
          </form>
        </template>

        <button type="button" class="ghost" @click="goHome">返回首页</button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import VantaBirdsBackdrop from '@/components/VantaBirdsBackdrop.vue'
import { userApi } from '@/config/ugc-api'
import axios from 'axios'

const route = useRoute()
const router = useRouter()

const isRegister = computed(() => route.path === '/register')

function goLogin() {
  router.replace({ path: '/login', query: route.query })
}

function goRegister() {
  router.replace({ path: '/register', query: route.query })
}

const loginUsername = ref('')
const loginPassword = ref('')
const loginLoading = ref(false)
const loginError = ref<string | null>(null)

const regUsername = ref('')
const regEmail = ref('')
const regPassword = ref('')
const regPassword2 = ref('')
const regLoading = ref(false)
const regError = ref<string | null>(null)

const goHome = () => router.push('/')

function loginErrMessage(e: unknown): string {
  if (axios.isAxiosError(e)) {
    const d = e.response?.data as { message?: string; detail?: string } | undefined
    const status = e.response?.status
    if (status === 403) {
      return d?.message || d?.detail || '账号状态异常，无法登录'
    }
    return d?.message || d?.detail || '登录失败，请检查用户名与密码'
  }
  return '登录失败，请检查用户名与密码'
}

function regErrMessage(e: unknown): string {
  if (axios.isAxiosError(e)) {
    const d = e.response?.data as { message?: string; detail?: string } | undefined
    return d?.message || d?.detail || '注册失败，请稍后重试'
  }
  return '注册失败，请稍后重试'
}

const onLogin = async () => {
  loginLoading.value = true
  loginError.value = null
  try {
    await userApi.login({
      username: loginUsername.value,
      password: loginPassword.value
    })
    const redirect =
      typeof route.query.redirect === 'string' && route.query.redirect
        ? route.query.redirect
        : '/'
    if (redirect.includes('user-management')) {
      const me = await userApi.getCurrentUser()
      const user = me.data?.data
      if (user?.role !== 'admin') {
        await userApi.logout()
        loginError.value = '该账号不是管理员，无法进入社区管理'
        return
      }
    }
    router.replace(redirect || '/')
  } catch (e) {
    loginError.value = loginErrMessage(e)
  } finally {
    loginLoading.value = false
  }
}

const onRegister = async () => {
  regError.value = null
  if (regPassword.value !== regPassword2.value) {
    regError.value = '两次输入的密码不一致'
    return
  }
  regLoading.value = true
  try {
    await userApi.register({
      username: regUsername.value,
      password: regPassword.value,
      email: regEmail.value
    })
    const redirect =
      typeof route.query.redirect === 'string' && route.query.redirect
        ? route.query.redirect
        : '/'
    router.replace(redirect)
  } catch (e) {
    regError.value = regErrMessage(e)
  } finally {
    regLoading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  background: #0b1220;
}

.auth-shell {
  position: relative;
  z-index: 2;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2rem;
  padding: 2rem 1.5rem 3rem;
}

@media (min-width: 900px) {
  .auth-shell {
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
    max-width: 1100px;
    margin: 0 auto;
    padding: 2rem 2.5rem;
  }
}

.banner {
  color: #fff;
  text-align: center;
  max-width: 36rem;
}

@media (min-width: 900px) {
  .banner {
    text-align: left;
    flex: 1;
  }
}

.banner-title {
  margin: 0;
  font-size: clamp(2rem, 5vw, 3.75rem);
  font-weight: 800;
  letter-spacing: 0.06em;
  text-shadow: 0 4px 32px rgba(0, 0, 0, 0.45);
  line-height: 1.15;
}

.banner-sub {
  margin: 1rem 0 0;
  font-size: clamp(0.7rem, 1.6vw, 0.85rem);
  font-weight: 500;
  letter-spacing: 0.35em;
  color: rgba(255, 255, 255, 0.72);
  text-shadow: 0 2px 12px rgba(0, 0, 0, 0.35);
}

.banner-line {
  margin: 1.75rem 0 0;
  font-size: 1.05rem;
  line-height: 1.6;
  color: rgba(255, 255, 255, 0.9);
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.35);
}

.banner-line.muted {
  margin-top: 0.5rem;
  font-size: 0.95rem;
  color: rgba(255, 255, 255, 0.55);
}

.card {
  width: 100%;
  max-width: 400px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 20px;
  padding: 28px;
  box-shadow: 0 24px 64px rgba(0, 0, 0, 0.35), 0 0 0 1px rgba(255, 255, 255, 0.2);
}

.tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  padding: 4px;
  background: rgba(255, 228, 236, 0.5);
  border-radius: 14px;
}

.tabs button {
  flex: 1;
  padding: 10px 16px;
  border: none;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  color: #ff8fab;
  background: transparent;
  transition: background 0.2s, color 0.2s;
}

.tabs button.active {
  background: linear-gradient(135deg, #ff6b9d 0%, #ff8fab 100%);
  color: #fff;
  box-shadow: 0 4px 12px rgba(255, 107, 157, 0.35);
}

.card-heading {
  margin: 0 0 8px;
  font-size: 22px;
  color: #ff6b9d;
}

.hint {
  margin: 0 0 20px;
  font-size: 13px;
  color: #666;
}

form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

label {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 14px;
  color: #444;
}

input {
  padding: 10px 14px;
  border: 2px solid #ffe4ec;
  border-radius: 10px;
  font-size: 15px;
  background: rgba(255, 255, 255, 0.95);
}

input:focus {
  outline: none;
  border-color: #ff8fab;
}

.error {
  margin: 0;
  font-size: 13px;
  color: #c0392b;
}

button[type='submit'] {
  margin-top: 8px;
  padding: 12px;
  border: none;
  border-radius: 12px;
  background: linear-gradient(135deg, #ff6b9d 0%, #ff8fab 100%);
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
}

button[type='submit']:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.ghost {
  margin-top: 16px;
  width: 100%;
  padding: 10px;
  border: 2px solid #ffe4ec;
  border-radius: 12px;
  background: transparent;
  color: #ff6b9d;
  font-size: 14px;
  cursor: pointer;
}

.ghost:hover {
  background: rgba(255, 107, 157, 0.06);
}
</style>
