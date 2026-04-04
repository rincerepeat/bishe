<template>
  <div class="user-management">
    <div class="header">
      <button class="back-btn" @click="goBack">← 返回</button>
      <h1>用户与社区管理</h1>
      <button type="button" class="logout-btn" @click="logout">退出登录</button>
    </div>
    <div class="tabs">
      <button :class="{ active: activeTab === 'users' }" @click="activeTab = 'users'">用户管理</button>
      <button :class="{ active: activeTab === 'content' }" @click="activeTab = 'content'">内容审核</button>
    </div>
    <div v-if="activeTab === 'users'" class="users-section">
      <h2>用户管理</h2>
      <div class="search-bar">
        <input type="text" v-model="userSearch" placeholder="搜索用户..." @input="fetchUsers" />
      </div>
      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="error" class="error-message">{{ error }}</div>
      <table v-else class="users-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>用户名</th>
            <th>邮箱</th>
            <th>注册时间</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in filteredUsers" :key="user.id">
            <td>{{ user.id }}</td>
            <td>{{ user.username }}</td>
            <td>{{ user.email }}</td>
            <td>{{ user.registerDate }}</td>
            <td>
              <span :class="['status', user.status]">{{ user.status === 'active' ? '活跃' : '禁用' }}</span>
            </td>
            <td>
              <button @click="toggleUserStatus(user.id)">
                {{ user.status === 'active' ? '禁用' : '启用' }}
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <div v-else-if="activeTab === 'content'" class="content-section">
      <h2>内容审核</h2>
      <div class="search-bar">
        <input type="text" v-model="contentSearch" placeholder="搜索内容..." />
        <select v-model="contentStatus" @change="fetchContent">
          <option value="all">全部状态</option>
          <option value="pending">待审核</option>
          <option value="approved">已通过</option>
          <option value="rejected">已拒绝</option>
        </select>
      </div>
      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="error" class="error-message">{{ error }}</div>
      <div v-else class="content-list">
        <div v-for="content in filteredContent" :key="content.id" class="content-item">
          <div class="content-preview">
            <img v-if="content.type === 'image'" :src="content.url" :alt="content.title" />
            <video v-else-if="content.type === 'video'" controls :src="content.url"></video>
          </div>
          <div class="content-info">
            <h3>{{ content.title }}</h3>
            <p class="content-description">{{ content.description }}</p>
            <div class="content-meta">
              <span class="author">{{ content.author }}</span>
              <span class="date">{{ formatDate(content.date) }}</span>
              <span :class="['status', content.status]">
                {{ content.status === 'pending' ? '待审核' : content.status === 'approved' ? '已通过' : '已拒绝' }}
              </span>
            </div>
            <div class="content-actions" v-if="content.status === 'pending'">
              <button class="approve-btn" @click="approveContent(content.id)">通过</button>
              <button class="reject-btn" @click="rejectContent(content.id)">拒绝</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { userApi, contentApi } from '@/config/ugc-api'

interface User {
  id: string
  username: string
  email: string
  registerDate: string
  status: 'active' | 'disabled'
  role?: string
}

interface Content {
  id: string
  type: 'image' | 'video'
  title: string
  description: string
  url: string
  author: string
  date: string
  status: 'pending' | 'approved' | 'rejected'
  likes?: number
  isLiked?: boolean
  annotations?: string[]
}

const router = useRouter()
const activeTab = ref<string>('users')
const userSearch = ref<string>('')
const contentSearch = ref<string>('')
const contentStatus = ref<string>('all')
const users = ref<User[]>([])
const contentList = ref<Content[]>([])
const loading = ref<boolean>(false)
const error = ref<string | null>(null)

const goBack = () => {
  router.push('/')
}

const logout = async () => {
  try {
    await userApi.logout()
  } catch {
    /* ignore */
  }
  router.replace('/login?redirect=/user-management')
}

const formatDate = (dateStr: string) => {
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

const fetchUsers = async () => {
  loading.value = true
  error.value = null
  try {
    const response = await userApi.getUsers({
      search: userSearch.value,
      page: 1,
      limit: 20
    })
    users.value = response.data.data.list
  } catch (err) {
    error.value = '获取用户失败，请重试'
    console.error('获取用户失败:', err)
  } finally {
    loading.value = false
  }
}

const fetchContent = async () => {
  loading.value = true
  error.value = null
  try {
    const status =
      contentStatus.value === 'all' ? 'all' : contentStatus.value
    const response = await contentApi.getModerationList({
      status,
      page: 1,
      limit: 100
    })
    contentList.value = response.data.data.list
  } catch (err) {
    error.value = '获取内容失败，请重试'
    console.error('获取内容失败:', err)
  } finally {
    loading.value = false
  }
}

const toggleUserStatus = async (id: string) => {
  try {
    const user = users.value.find(item => item.id === id)
    if (user) {
      const newStatus = user.status === 'active' ? 'disabled' : 'active'
      await userApi.updateUserStatus(id, newStatus)
      user.status = newStatus as 'active' | 'disabled'
    }
  } catch (err) {
    console.error('更新用户状态失败:', err)
  }
}

const approveContent = async (id: string) => {
  try {
    await contentApi.approveContent(id)
    await fetchContent()
  } catch (err) {
    console.error('审核内容失败:', err)
  }
}

const rejectContent = async (id: string) => {
  try {
    await contentApi.rejectContent(id)
    await fetchContent()
  } catch (err) {
    console.error('拒绝内容失败:', err)
  }
}

const filteredUsers = computed(() => {
  return users.value
})

const filteredContent = computed(() => {
  let result = [...contentList.value]

  if (contentSearch.value) {
    result = result.filter(item => 
      item.title.toLowerCase().includes(contentSearch.value.toLowerCase()) ||
      item.description.toLowerCase().includes(contentSearch.value.toLowerCase()) ||
      item.author.toLowerCase().includes(contentSearch.value.toLowerCase())
    )
  }
  
  return result
})

watch(activeTab, (tab) => {
  if (tab === 'content') {
    fetchContent()
  }
})

onMounted(() => {
  fetchUsers()
  fetchContent()
})
</script>

<style scoped>
.user-management {
  min-height: 100vh;
  background: linear-gradient(180deg, #fff5f7 0%, #ffe4ec 100%);
  padding: 20px;
}

.header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  flex-wrap: wrap;
}

.logout-btn {
  margin-left: auto;
  padding: 10px 18px;
  border: 2px solid #ffe4ec;
  border-radius: 24px;
  background: white;
  color: #ff6b9d;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
}

.logout-btn:hover {
  border-color: #ff8fab;
  background: #fff5f7;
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
  margin: 0 0 20px 0;
}

h3 {
  font-size: 18px;
  color: #ff6b9d;
  margin: 0 0 8px 0;
}

.tabs {
  display: flex;
  margin-bottom: 24px;
  background: white;
  border-radius: 16px;
  padding: 8px;
  gap: 8px;
  box-shadow: 0 4px 16px rgba(255, 107, 157, 0.1);
}

.tabs button {
  background: transparent;
  border: none;
  padding: 12px 24px;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: 12px;
  color: #ffb6c1;
  font-weight: 500;
}

.tabs button.active {
  background: linear-gradient(135deg, #ff6b9d 0%, #ff8fab 100%);
  color: white;
}

.tabs button:hover:not(.active) {
  background: #fff5f7;
  color: #ff6b9d;
}

.users-section,
.content-section {
  background: white;
  border-radius: 20px;
  padding: 24px;
  box-shadow: 0 4px 16px rgba(255, 107, 157, 0.1);
}

.search-bar {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
  flex-wrap: wrap;
}

.search-bar input {
  flex: 1;
  min-width: 200px;
  padding: 12px 20px;
  border: 2px solid #ffe4ec;
  border-radius: 12px;
  font-size: 14px;
  color: #ff6b9d;
  outline: none;
  transition: all 0.3s ease;
}

.search-bar input:focus {
  border-color: #ff8fab;
}

.search-bar select {
  padding: 12px 20px;
  border: 2px solid #ffe4ec;
  border-radius: 12px;
  font-size: 14px;
  color: #ff6b9d;
  background: white;
  cursor: pointer;
  outline: none;
  transition: all 0.3s ease;
}

.search-bar select:hover,
.search-bar select:focus {
  border-color: #ff8fab;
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

.users-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
  border-radius: 16px;
  overflow: hidden;
}

.users-table th,
.users-table td {
  padding: 16px;
  text-align: left;
  border-bottom: 2px solid #ffe4ec;
  /* 覆盖全局 body 浅色字，否则在浅底表格里像「空白」 */
  color: #333;
}

.users-table th {
  background: #fff5f7;
  font-weight: 600;
  color: #ff6b9d;
}

.users-table tr:hover {
  background: #fff9fa;
}

.status {
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
}

.status.active {
  background: #d4edda;
  color: #155724;
}

.status.disabled {
  background: #f8d7da;
  color: #721c24;
}

.status.pending {
  background: #fff3cd;
  color: #856404;
}

.status.approved {
  background: #d4edda;
  color: #155724;
}

.status.rejected {
  background: #f8d7da;
  color: #721c24;
}

.users-table button,
.content-actions button {
  padding: 8px 16px;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
  font-weight: 500;
}

.users-table button {
  background: linear-gradient(135deg, #ff8fab 0%, #ffb6c1 100%);
  color: white;
}

.users-table button:hover {
  transform: scale(1.05);
}

.content-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 24px;
}

.content-item {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(255, 107, 157, 0.1);
  display: flex;
  flex-direction: column;
  border: 2px solid #ffe4ec;
}

.content-preview {
  width: 100%;
  height: 200px;
  overflow: hidden;
}

.content-preview img,
.content-preview video {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.content-info {
  padding: 20px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.content-description {
  font-size: 14px;
  color: #999;
  margin: 0 0 16px 0;
  line-height: 1.5;
}

.content-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  font-size: 13px;
  margin-bottom: 16px;
  align-items: center;
}

.author {
  color: #ff6b9d;
  font-weight: 500;
}

.date {
  color: #999;
}

.content-actions {
  display: flex;
  gap: 12px;
  margin-top: auto;
}

.approve-btn {
  background: linear-gradient(135deg, #2ecc71 0%, #27ae60 100%);
  color: white;
  flex: 1;
}

.approve-btn:hover {
  transform: scale(1.02);
}

.reject-btn {
  background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
  color: white;
  flex: 1;
}

.reject-btn:hover {
  transform: scale(1.02);
}
</style>
