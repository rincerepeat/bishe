<template>
  <div class="home-container">
    <div class="header">
      <h1>AI RAG Agent</h1>
      <p class="subtitle">选择您需要的AI应用</p>
    </div>
    <div class="app-cards">
      <div class="app-card" @click="goToTellMe">
        <div class="card-icon">💬</div>
        <h2>Tell Me</h2>
        <p>智能对话助手，随时为您解答问题</p>
      </div>
      <div class="app-card" @click="goToAiAgent">
        <div class="card-icon">🤖</div>
        <h2>AI 智能体</h2>
        <p>强大的AI智能体，提供专业服务</p>
      </div>
      <div class="app-card" @click="goToContentGeneration">
        <div class="card-icon">🎬</div>
        <h2>内容生成</h2>
        <p>支持图文、短视频生成，沉浸式剪辑效果</p>
      </div>
      <div class="app-card" @click="goToContentConsumption">
        <div class="card-icon">👀</div>
        <h2>内容发现</h2>
        <p>个性化推荐、沉浸式体验、社交互动</p>
      </div>
      <div class="app-card" @click="goToLocalServices">
        <div class="card-icon">🏪</div>
        <h2>本地服务</h2>
        <p>商家对接、个性化本地生活服务推荐</p>
      </div>
      <div class="app-card" @click="goToUserManagement">
        <div class="card-icon">👥</div>
        <h2>社区管理</h2>
        <p>用户管理、UGC内容审核与质量管控</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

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
  padding: 20px;
  background: linear-gradient(180deg, #fff5f7 0%, #ffe4ec 50%, #ffd6e8 100%);
  position: relative;
  overflow: hidden;
}

.home-container::before {
  content: '';
  position: absolute;
  top: -100px;
  right: -100px;
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(255, 182, 193, 0.3) 0%, transparent 70%);
  border-radius: 50%;
}

.home-container::after {
  content: '';
  position: absolute;
  bottom: -150px;
  left: -100px;
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(255, 105, 180, 0.2) 0%, transparent 70%);
  border-radius: 50%;
}

.header {
  text-align: center;
  color: #ff6b9d;
  margin-bottom: 50px;
  position: relative;
  z-index: 1;
}

.header h1 {
  font-size: 52px;
  margin-bottom: 12px;
  font-weight: 700;
  background: linear-gradient(135deg, #ff6b9d 0%, #ff8fab 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  text-shadow: 2px 2px 4px rgba(255, 107, 157, 0.1);
}

.subtitle {
  font-size: 18px;
  color: #ff8fab;
  font-weight: 500;
  letter-spacing: 1px;
}

.app-cards {
  display: flex;
  gap: 32px;
  flex-wrap: wrap;
  justify-content: center;
  position: relative;
  z-index: 1;
}

.app-card {
  background: white;
  border-radius: 28px;
  padding: 48px 36px;
  width: 320px;
  text-align: center;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  box-shadow: 0 8px 24px rgba(255, 107, 157, 0.15),
              0 4px 12px rgba(255, 107, 157, 0.1);
  border: 2px solid transparent;
  position: relative;
  overflow: hidden;
}

.app-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 6px;
  background: linear-gradient(90deg, #ff6b9d 0%, #ff8fab 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.app-card:hover {
  transform: translateY(-12px) scale(1.02);
  box-shadow: 0 16px 40px rgba(255, 107, 157, 0.25),
              0 8px 20px rgba(255, 107, 157, 0.15);
  border-color: #ff8fab;
}

.app-card:hover::before {
  opacity: 1;
}

.card-icon {
  font-size: 72px;
  margin-bottom: 24px;
  filter: drop-shadow(0 4px 8px rgba(255, 107, 157, 0.2));
  transition: transform 0.3s ease;
}

.app-card:hover .card-icon {
  transform: scale(1.1) rotate(5deg);
}

.app-card h2 {
  font-size: 26px;
  color: #ff6b9d;
  margin-bottom: 12px;
  font-weight: 600;
}

.app-card p {
  color: #ff8fab;
  font-size: 15px;
  line-height: 1.7;
  font-weight: 400;
}

@media (max-width: 768px) {
  .header h1 {
    font-size: 36px;
  }

  .app-cards {
    gap: 20px;
  }

  .app-card {
    width: 280px;
    padding: 36px 24px;
  }
}
</style>
