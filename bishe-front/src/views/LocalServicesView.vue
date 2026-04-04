<template>
  <div class="local-services">
    <div class="header">
      <button class="back-btn" @click="goBack">← 返回</button>
      <h1>本地生活服务</h1>
    </div>
    <div class="recommendation-section">
      <h2>个性化推荐</h2>
      <p class="subtitle">基于您的UGC内容偏好，我们为您推荐以下本地服务</p>
      <p v-if="preferenceHint" class="pref-note">{{ preferenceHint }}</p>
      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="error" class="error-message">{{ error }}</div>
      <div v-else class="service-grid">
        <div v-for="service in recommendedServices" :key="service.id" class="service-card">
          <div class="service-image">
            <img :src="service.image" :alt="service.name" />
          </div>
          <div class="service-info">
            <h3>{{ service.name }}</h3>
            <p class="service-description">{{ service.description }}</p>
            <div class="service-meta">
              <span class="price">{{ service.price }}</span>
              <span class="rating">{{ formatRating(service.rating) }} ★</span>
            </div>
            <button class="book-btn" @click="bookService(service.id)">预约服务</button>
          </div>
        </div>
      </div>
    </div>
    <div class="merchant-section">
      <h2>商家服务对接</h2>
      <div class="merchant-list">
        <div v-for="merchant in merchants" :key="merchant.id" class="merchant-card">
          <h3>{{ merchant.name }}</h3>
          <p class="merchant-description">{{ merchant.description }}</p>
          <div class="merchant-services">
            <h4>提供服务</h4>
            <ul>
              <li v-for="(service, index) in merchant.services" :key="index">{{ service }}</li>
            </ul>
          </div>
          <button class="contact-btn" @click="contactMerchant(merchant.id)">联系商家</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { serviceApi } from '@/config/ugc-api'

interface Service {
  id: string
  name: string
  description: string
  image: string
  price: string
  rating: number
}

interface Merchant {
  id: string
  name: string
  description: string
  services: string[]
}

const router = useRouter()
const recommendedServices = ref<Service[]>([])
const merchants = ref<Merchant[]>([])
const loading = ref<boolean>(false)
const error = ref<string | null>(null)
const preferenceHint = ref<string>('')

const formatRating = (r: number | string | undefined | null) => {
  const n = Number(r)
  return Number.isFinite(n) ? n.toFixed(1) : '0.0'
}

const goBack = () => {
  router.push('/')
}

const fetchServices = async () => {
  loading.value = true
  error.value = null
  try {
    const raw = localStorage.getItem('ugcPreferredType')
    const preferredType =
      raw === 'image' || raw === 'video' ? raw : undefined
    if (preferredType) {
      preferenceHint.value =
        preferredType === 'video'
          ? '已根据您在内容消费页的偏好（短视频）调整推荐排序'
          : '已根据您在内容消费页的偏好（图文）调整推荐排序'
    } else {
      preferenceHint.value =
        '将根据您在内容消费页的点赞类型自动排序；也可先去「探索发现」浏览或点赞'
    }
    const response = await serviceApi.getRecommendedServices({
      page: 1,
      limit: 12,
      preferredType
    })
    recommendedServices.value = response.data.data.list
  } catch (err) {
    error.value = '获取服务失败，请重试'
    console.error('获取服务失败:', err)
  } finally {
    loading.value = false
  }
}

const fetchMerchants = async () => {
  try {
    const response = await serviceApi.getMerchants({
      page: 1,
      limit: 10
    })
    merchants.value = response.data.data.list
  } catch (err) {
    console.error('获取商家失败:', err)
  }
}

const bookService = async (id: string) => {
  try {
    const service = recommendedServices.value.find(s => s.id === id)
    if (service) {
      await serviceApi.bookService(id, {
        date: new Date().toISOString().split('T')[0],
        time: '14:00',
        people: 2
      })
      alert(`预约服务: ${service.name} 成功`)
    }
  } catch (err) {
    console.error('预约服务失败:', err)
    alert('预约服务失败，请重试')
  }
}

const contactMerchant = async (id: string) => {
  try {
    const merchant = merchants.value.find(m => m.id === id)
    if (merchant) {
      await serviceApi.contactMerchant(id, {
        message: '您好，我想咨询一下相关服务'
      })
      alert(`联系商家: ${merchant.name} 成功`)
    }
  } catch (err) {
    console.error('联系商家失败:', err)
    alert('联系商家失败，请重试')
  }
}

onMounted(() => {
  fetchServices()
  fetchMerchants()
})
</script>

<style scoped>
.local-services {
  min-height: 100vh;
  background: linear-gradient(180deg, #fff5f7 0%, #ffe4ec 100%);
  padding: 20px;
}

.header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.back-btn {
  background: linear-gradient(135deg, #ff8fab 0%, #ffb6c1 100%);
  border: none;
  color: white;
  padding: 10px 20px;
  border-radius: 24px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.back-btn:hover {
  transform: translateX(-3px);
  box-shadow: 0 4px 12px rgba(255, 107, 157, 0.3);
}

h1 {
  font-size: 28px;
  color: #ff6b9d;
  margin: 0;
}

h2 {
  font-size: 22px;
  color: #ff6b9d;
  margin: 0 0 12px 0;
}

h3 {
  font-size: 18px;
  color: #ff6b9d;
  margin: 0 0 12px 0;
}

h4 {
  font-size: 16px;
  color: #ff6b9d;
  margin: 0 0 12px 0;
}

.subtitle {
  color: #999;
  margin: 0 0 24px 0;
  font-size: 15px;
}

.pref-note {
  color: #ff8fab;
  font-size: 13px;
  margin: -12px 0 20px 0;
  line-height: 1.5;
}

.recommendation-section,
.merchant-section {
  background: white;
  border-radius: 20px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 4px 16px rgba(255, 107, 157, 0.1);
}

.loading,
.error-message {
  text-align: center;
  padding: 48px;
  font-size: 18px;
  color: #ff6b9d;
}

.error-message {
  color: #e55a8b;
}

.service-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 24px;
}

.service-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(255, 107, 157, 0.1);
  transition: transform 0.3s ease;
  border: 2px solid #ffe4ec;
}

.service-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(255, 107, 157, 0.2);
}

.service-image {
  width: 100%;
  height: 180px;
  overflow: hidden;
}

.service-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.service-info {
  padding: 20px;
}

.service-description {
  color: #999;
  font-size: 14px;
  margin: 0 0 16px 0;
  line-height: 1.5;
}

.service-meta {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
  align-items: center;
}

.price {
  font-weight: 700;
  color: #ff6b9d;
  font-size: 18px;
}

.rating {
  color: #f59e0b;
  font-weight: 600;
}

.book-btn {
  background: linear-gradient(135deg, #ff6b9d 0%, #ff8fab 100%);
  color: white;
  border: none;
  padding: 14px;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  width: 100%;
}

.book-btn:hover {
  transform: scale(1.02);
  box-shadow: 0 4px 12px rgba(255, 107, 157, 0.3);
}

.merchant-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(320px, 1fr));
  gap: 24px;
}

.merchant-card {
  background: white;
  padding: 24px;
  border-radius: 16px;
  box-shadow: 0 2px 8px rgba(255, 107, 157, 0.1);
  border: 2px solid #ffe4ec;
}

.merchant-description {
  color: #999;
  font-size: 14px;
  margin: 0 0 16px 0;
  line-height: 1.5;
}

.merchant-services ul {
  list-style: none;
  padding: 0;
  margin: 0 0 20px 0;
}

.merchant-services li {
  background: #fff5f7;
  padding: 10px 16px;
  border-radius: 8px;
  margin-bottom: 8px;
  color: #ff6b9d;
}

.contact-btn {
  background: linear-gradient(135deg, #2ecc71 0%, #27ae60 100%);
  color: white;
  border: none;
  padding: 14px;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  width: 100%;
}

.contact-btn:hover {
  transform: scale(1.02);
  box-shadow: 0 4px 12px rgba(46, 204, 113, 0.3);
}
</style>
