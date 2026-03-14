<template>
  <div class="home-container">
    <div class="particles" aria-hidden="true">
      <div class="particle" v-for="i in 20" :key="i" :style="particleStyle(i)"></div>
    </div>
    <div class="header">
      <div class="logo-container">
        <div class="logo-icon">🌆</div>
        <div class="logo-text">
          <h1>沉浸式本地生活</h1>
          <h2>UGC互动平台</h2>
        </div>
      </div>
      <p class="subtitle">探索城市 · 分享生活 · 发现美好</p>
    </div>
    <div class="app-cards">
      <div class="app-card ai-feature" @click="goToTellMe">
        <div class="card-bg"></div>
        <div class="card-content">
          <div class="card-icon">💬</div>
          <h2>AI 对话</h2>
          <p>智能对话助手，随时为您解答问题</p>
        </div>
      </div>
      <div class="app-card ai-feature" @click="goToAiAgent">
        <div class="card-bg"></div>
        <div class="card-content">
          <div class="card-icon">🤖</div>
          <h2>AI 智能体</h2>
          <p>强大的AI智能体，提供专业服务</p>
        </div>
      </div>
      <div class="app-card ugc-feature" @click="goToContentGeneration">
        <div class="card-bg"></div>
        <div class="card-content">
          <div class="card-icon">🎬</div>
          <h2>内容创作</h2>
          <p>支持图文、短视频生成，沉浸式剪辑效果</p>
        </div>
      </div>
      <div class="app-card ugc-feature" @click="goToContentConsumption">
        <div class="card-bg"></div>
        <div class="card-content">
          <div class="card-icon">👀</div>
          <h2>探索发现</h2>
          <p>个性化推荐、沉浸式体验、社交互动</p>
        </div>
      </div>
      <div class="app-card ugc-feature" @click="goToLocalServices">
        <div class="card-bg"></div>
        <div class="card-content">
          <div class="card-icon">🏪</div>
          <h2>本地生活</h2>
          <p>商家对接、个性化本地生活服务推荐</p>
        </div>
      </div>
      <div class="app-card admin-feature" @click="goToUserManagement">
        <div class="card-bg"></div>
        <div class="card-content">
          <div class="card-icon">👥</div>
          <h2>社区管理</h2>
          <p>用户管理、UGC内容审核与质量管控</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ref, computed } from 'vue'

const router = useRouter()

const particleStyle = (index: number) => {
  return {
    left: `${Math.random() * 100}%`,
    top: `${Math.random() * 100}%`,
    animationDelay: `${Math.random() * 10}s`,
    animationDuration: `${10 + Math.random() * 10}s`
  }
}

const goToTellMe = () => {
  router.push('/tell-me')
}

const goToAiAgent = () => {
  router.push('/ai-agent')
}

const goToContentGeneration = () => {
  router.push('/content-generation')
}

const goToContentConsumption = () => {
  router.push('/content-consumption')
}

const goToLocalServices = () => {
  router.push('/local-services')
}

const goToUserManagement = () => {
  router.push('/user-management')
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  position: relative;
  overflow: hidden;
}

.particles {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 0;
}

.particle {
  position: absolute;
  width: 4px;
  height: 4px;
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
  border-radius: 50%;
  animation: float 20s infinite ease-in-out;
  opacity: 0.6;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) translateX(0);
    opacity: 0.6;
  }
  25% {
    transform: translateY(-100px) translateX(50px);
    opacity: 0.3;
  }
  50% {
    transform: translateY(-200px) translateX(-30px);
    opacity: 0.8;
  }
  75% {
    transform: translateY(-100px) translateX(-50px);
    opacity: 0.4;
  }
}

.header {
  text-align: center;
  margin-bottom: 60px;
  position: relative;
  z-index: 1;
}

.logo-container {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;
  margin-bottom: 16px;
}

.logo-icon {
  font-size: 64px;
  animation: bounce 2s infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.logo-text h1 {
  font-size: 48px;
  font-weight: 800;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 50%, var(--accent-color) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: 2px;
  margin: 0;
  line-height: 1.1;
}

.logo-text h2 {
  font-size: 24px;
  font-weight: 600;
  color: var(--text-secondary);
  margin: 0;
  letter-spacing: 4px;
  text-transform: uppercase;
}

.subtitle {
  font-size: 20px;
  color: var(--text-secondary);
  font-weight: 400;
  letter-spacing: 3px;
  margin-top: 20px;
}

.app-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 32px;
  position: relative;
  z-index: 1;
  max-width: 1200px;
  width: 100%;
}

.app-card {
  position: relative;
  width: 100%;
  aspect-ratio: 1;
  border-radius: 24px;
  cursor: pointer;
  overflow: hidden;
  transition: all 0.5s cubic-bezier(0.23, 1, 0.32, 1);
}

.card-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: var(--glass-bg);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid var(--glass-border);
  transition: all 0.5s ease;
}

.ai-feature .card-bg {
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.3) 0%, rgba(16, 185, 129, 0.2) 100%);
}

.ugc-feature .card-bg {
  background: linear-gradient(135deg, rgba(236, 72, 153, 0.3) 0%, rgba(99, 102, 241, 0.2) 100%);
}

.admin-feature .card-bg {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.3) 0%, rgba(99, 102, 241, 0.2) 100%);
}

.card-content {
  position: relative;
  z-index: 1;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 32px;
  text-align: center;
}

.card-icon {
  font-size: 72px;
  margin-bottom: 24px;
  filter: drop-shadow(0 8px 16px rgba(0, 0, 0, 0.3));
  transition: all 0.5s cubic-bezier(0.23, 1, 0.32, 1);
}

.app-card h2 {
  font-size: 24px;
  color: var(--text-primary);
  margin-bottom: 12px;
  font-weight: 700;
  letter-spacing: 1px;
  transition: all 0.3s ease;
}

.app-card p {
  color: var(--text-secondary);
  font-size: 14px;
  line-height: 1.6;
  font-weight: 400;
  transition: all 0.3s ease;
}

.app-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, transparent 0%, rgba(255, 255, 255, 0.1) 100%);
  opacity: 0;
  transition: opacity 0.5s ease;
  z-index: 0;
}

.app-card:hover {
  transform: translateY(-16px) scale(1.02);
  box-shadow: 0 32px 64px rgba(0, 0, 0, 0.4),
              0 0 60px rgba(99, 102, 241, 0.3);
}

.app-card:hover::before {
  opacity: 1;
}

.app-card:hover .card-bg {
  border-color: rgba(255, 255, 255, 0.3);
}

.app-card:hover .card-icon {
  transform: scale(1.2) rotate(10deg);
  filter: drop-shadow(0 16px 32px rgba(0, 0, 0, 0.4));
}

.app-card:hover h2 {
  color: white;
  text-shadow: 0 0 20px rgba(255, 255, 255, 0.5);
}

.app-card:hover p {
  color: rgba(255, 255, 255, 0.9);
}

@media (max-width: 1200px) {
  .app-cards {
    grid-template-columns: repeat(2, 1fr);
    max-width: 800px;
  }
}

@media (max-width: 768px) {
  .home-container {
    padding: 20px;
  }

  .logo-container {
    flex-direction: column;
    gap: 12px;
  }

  .logo-icon {
    font-size: 48px;
  }

  .logo-text h1 {
    font-size: 32px;
  }

  .logo-text h2 {
    font-size: 16px;
  }

  .subtitle {
    font-size: 14px;
    letter-spacing: 2px;
  }

  .app-cards {
    grid-template-columns: 1fr;
    gap: 20px;
    max-width: 320px;
  }

  .card-content {
    padding: 24px;
  }

  .card-icon {
    font-size: 56px;
    margin-bottom: 16px;
  }

  .app-card h2 {
    font-size: 20px;
  }

  .app-card p {
    font-size: 13px;
  }
}
</style>
