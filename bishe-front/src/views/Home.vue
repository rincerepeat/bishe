<template>
  <div class="home-page">
    <section class="welcome">
      <h1>欢迎回来，{{ displayName }}</h1>
      <p class="lead">探索城市 · 分享生活 · 发现美好</p>
      <p class="tip">请从左侧菜单进入各功能模块。</p>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { userApi } from '@/config/ugc-api'

const username = ref<string>('')

onMounted(async () => {
  try {
    const r = await userApi.getCurrentUser()
    const u = r.data?.data as { username?: string } | undefined
    if (u?.username) username.value = u.username
  } catch {
    username.value = ''
  }
})

const displayName = computed(() => username.value || '用户')
</script>

<style scoped>
.home-page {
  padding: 32px 28px 48px;
  max-width: 720px;
}

.welcome h1 {
  margin: 0 0 12px;
  font-size: 26px;
  font-weight: 700;
  color: #f8fafc;
  letter-spacing: 0.02em;
}

.lead {
  margin: 0 0 8px;
  font-size: 16px;
  color: #94a3b8;
}

.tip {
  margin: 0;
  font-size: 14px;
  color: #64748b;
}
</style>
