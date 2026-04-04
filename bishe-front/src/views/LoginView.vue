<template>
  <div class="login-page">
    <div ref="vantaRef" class="vanta-bg" aria-hidden="true" />
    <div class="vanta-overlay" aria-hidden="true" />
    <div class="login-shell">
      <div class="banner">
        <h1 class="banner-title">沉浸式本地生活</h1>
        <h2 class="banner-sub">
          IMMERSIVE&ensp;&ensp;LOCAL&ensp;&ensp;LIFE&ensp;&ensp;UGC
        </h2>
        <p class="banner-line">探索城市 · 分享生活 · 发现美好</p>
        <p class="banner-line muted">登录后即可使用全站功能</p>
      </div>
      <div class="card">
        <h2 class="card-heading">登录</h2>
        <p class="hint">
          进入「社区管理」需管理员账号。登录态无操作约 2 小时后失效。
        </p>
        <form @submit.prevent="onSubmit">
          <label>
            <span>用户名</span>
            <input v-model.trim="username" type="text" autocomplete="username" required />
          </label>
          <label>
            <span>密码</span>
            <input v-model="password" type="password" autocomplete="current-password" required />
          </label>
          <p v-if="error" class="error">{{ error }}</p>
          <button type="submit" :disabled="loading">{{ loading ? '登录中…' : '登录' }}</button>
        </form>
        <p class="footer-link">
          还没有账号？
          <router-link :to="registerLink">去注册</router-link>
        </p>
        <button type="button" class="ghost" @click="goHome">返回首页</button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { userApi } from '@/config/ugc-api'
import axios from 'axios'

const route = useRoute()
const router = useRouter()

const registerLink = computed(() => {
  const r = route.query.redirect
  if (typeof r === 'string' && r) {
    return { path: '/register', query: { redirect: r } }
  }
  return '/register'
})
const username = ref('')
const password = ref('')
const loading = ref(false)
const error = ref<string | null>(null)

const vantaRef = ref<HTMLElement | null>(null)
let vantaEffect: { destroy: () => void } | null = null
let vantaCancelled = false

onMounted(() => {
  nextTick(() => {
    const el = vantaRef.value
    if (!el) return
    void (async () => {
      try {
        const [THREE, { default: BIRDS }] = await Promise.all([
          import('three'),
          import('vanta/src/vanta.birds.js')
        ])
        if (vantaCancelled || !vantaRef.value) return
        vantaEffect = BIRDS({
          el: vantaRef.value,
          THREE,
          mouseControls: true,
          touchControls: true,
          gyroControls: false,
          minHeight: 200,
          minWidth: 200,
          scale: 1,
          scaleMobile: 1,
          // 与参考代码一致的配色（十进制）；背景深色衬托飞鸟
          color1: 14381274,
          color2: 16443110,
          backgroundColor: 0x0b1220,
          birdSize: 1.15,
          wingSpan: 22,
          quantity: 3,
          speedLimit: 4.5,
          separation: 25,
          alignment: 22,
          cohesion: 22
        })
      } catch (e) {
        console.warn('Vanta BIRDS 初始化失败，使用纯色背景', e)
      }
    })()
  })
})

onBeforeUnmount(() => {
  vantaCancelled = true
  vantaEffect?.destroy()
  vantaEffect = null
})

const goHome = () => router.push('/')

function errMessage(e: unknown): string {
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

const onSubmit = async () => {
  loading.value = true
  error.value = null
  try {
    await userApi.login({
      username: username.value,
      password: password.value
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
        error.value = '该账号不是管理员，无法进入社区管理'
        return
      }
    }
    router.replace(redirect || '/')
  } catch (e) {
    error.value = errMessage(e)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  background: #0b1220;
}

.vanta-bg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}

.vanta-bg :deep(canvas) {
  display: block;
}

/* 轻微暗角，保证左侧文案与右侧表单可读 */
.vanta-overlay {
  position: absolute;
  inset: 0;
  z-index: 1;
  pointer-events: none;
  background: radial-gradient(ellipse 80% 70% at 70% 40%, transparent 0%, rgba(11, 18, 32, 0.55) 70%),
    linear-gradient(105deg, rgba(11, 18, 32, 0.75) 0%, transparent 45%);
}

.login-shell {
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
  .login-shell {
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
.footer-link {
  margin: 16px 0 0;
  font-size: 14px;
  color: #666;
  text-align: center;
}
.footer-link a {
  color: #ff6b9d;
  font-weight: 600;
  text-decoration: none;
}
.footer-link a:hover {
  text-decoration: underline;
}
.ghost {
  margin-top: 12px;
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
