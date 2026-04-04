<template>
  <div class="content-consumption">
    <div class="header">
      <button class="back-btn" @click="goBack">← 返回</button>
      <h1>内容消费与发现</h1>
    </div>
    <div class="filter-section">
      <h2>筛选</h2>
      <div class="filters">
        <select v-model="selectedCategory" @change="fetchContent">
          <option value="all">全部分类</option>
          <option value="image">图文</option>
          <option value="video">短视频</option>
        </select>
        <select v-model="selectedSort" @change="fetchContent">
          <option value="recommended">个性化推荐</option>
          <option value="latest">最新发布</option>
          <option value="popular">热门内容</option>
        </select>
      </div>
    </div>
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="error" class="error-message">{{ error }}</div>
    <div v-else class="content-grid">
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
          </div>
          <div v-if="content.annotations?.length" class="annotation-chips">
            <span v-for="(ann, idx) in content.annotations" :key="idx" class="chip">{{ ann }}</span>
          </div>
          <div class="content-actions">
            <button class="like-btn" :class="{ liked: content.isLiked }" @click="toggleLike(content.id)">
              {{ content.isLiked ? '❤️' : '🤍' }} ({{ content.likes }})
            </button>
            <button class="comment-btn" @click="showComments(content.id)">
              💬 ({{ content.comments.length }})
            </button>
            <button class="share-btn">📤</button>
          </div>
          <div v-if="content.id === selectedContentId" class="comments-section">
            <h4>评论</h4>
            <div class="comments-list">
              <div v-for="(comment, index) in content.comments" :key="index" class="comment">
                <span class="comment-author">{{ comment.author }}:</span>
                <span class="comment-content">{{ comment.content }}</span>
              </div>
            </div>
            <div class="add-comment">
              <input type="text" v-model="newComment" placeholder="写下你的评论..." @keydown.enter="addComment(content.id)" />
              <button @click="addComment(content.id)">发布</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { contentApi } from '@/config/ugc-api'

interface Comment {
  id?: string
  author: string
  content: string
  date?: string
}

interface Content {
  id: string
  type: 'image' | 'video'
  title: string
  description: string
  url: string
  author: string
  date: string
  likes: number
  isLiked: boolean
  comments: Comment[]
  annotations?: string[]
  status?: string
}

const router = useRouter()
const selectedCategory = ref<string>('all')
const selectedSort = ref<string>('recommended')
const selectedContentId = ref<string | null>(null)
const newComment = ref<string>('')
const contentList = ref<Content[]>([])
const loading = ref<boolean>(false)
const error = ref<string | null>(null)

const goBack = () => {
  router.push('/')
}

const formatDate = (dateStr: string) => {
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

const fetchContent = async () => {
  loading.value = true
  error.value = null
  try {
    const response = await contentApi.getRecommendedContent({
      category: selectedCategory.value,
      sort: selectedSort.value,
      page: 1,
      limit: 20
    })
    contentList.value = response.data.data.list
    if (selectedCategory.value === 'image' || selectedCategory.value === 'video') {
      localStorage.setItem('ugcPreferredType', selectedCategory.value)
    }
  } catch (err) {
    error.value = '获取内容失败，请重试'
    console.error('获取内容失败:', err)
  } finally {
    loading.value = false
  }
}

const toggleLike = async (id: string) => {
  try {
    const content = contentList.value.find(item => item.id === id)
    if (content) {
      const response = content.isLiked 
        ? await contentApi.unlikeContent(id)
        : await contentApi.likeContent(id)
      
      const data = response.data.data
      content.isLiked = data.isLiked
      content.likes = data.likes
      if (content.isLiked) {
        localStorage.setItem('ugcPreferredType', content.type)
      }
    }
  } catch (err) {
    console.error('操作失败:', err)
  }
}

const showComments = (id: string) => {
  selectedContentId.value = selectedContentId.value === id ? null : id
}

const addComment = async (id: string) => {
  if (!newComment.value.trim()) return
  
  try {
    const response = await contentApi.addComment(id, newComment.value.trim())
    const newCommentData = response.data.data
    
    const content = contentList.value.find(item => item.id === id)
    if (content) {
      content.comments.push({
        id: newCommentData.id,
        author: newCommentData.author,
        content: newCommentData.content,
        date: newCommentData.date
      })
      newComment.value = ''
    }
  } catch (err) {
    console.error('添加评论失败:', err)
  }
}

const filteredContent = computed(() => {
  return contentList.value
})

onMounted(() => {
  fetchContent()
})
</script>

<style scoped>
.content-consumption {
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
  font-size: 20px;
  color: #ff6b9d;
  margin: 0 0 16px 0;
}

h4 {
  font-size: 16px;
  color: #ff6b9d;
  margin: 0 0 12px 0;
}

.filter-section {
  background: white;
  border-radius: 20px;
  padding: 20px;
  margin-bottom: 24px;
  box-shadow: 0 4px 16px rgba(255, 107, 157, 0.1);
}

.filters {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.filters select {
  padding: 12px 16px;
  border: 2px solid #ffe4ec;
  border-radius: 12px;
  font-size: 14px;
  color: #ff6b9d;
  background: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.filters select:hover,
.filters select:focus {
  border-color: #ff8fab;
  outline: none;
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

.content-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
}

.content-item {
  background: white;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(255, 107, 157, 0.1);
  transition: transform 0.3s ease;
}

.content-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(255, 107, 157, 0.2);
}

.content-preview {
  width: 100%;
  height: 220px;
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
}

.content-info h3 {
  font-size: 18px;
  color: #ff6b9d;
  margin: 0 0 8px 0;
}

.content-description {
  font-size: 14px;
  color: #999;
  margin: 0 0 16px 0;
  line-height: 1.5;
}

.content-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #ffb6c1;
  margin-bottom: 16px;
}

.annotation-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 14px;
}

.annotation-chips .chip {
  font-size: 12px;
  padding: 4px 10px;
  border-radius: 999px;
  background: linear-gradient(135deg, #fff5f7 0%, #ffe4ec 100%);
  color: #c94f7c;
  border: 1px solid #ffd6e0;
}

.content-actions {
  display: flex;
  gap: 12px;
}

.content-actions button {
  background: #fff5f7;
  border: none;
  padding: 10px 16px;
  border-radius: 20px;
  cursor: pointer;
  font-size: 16px;
  transition: all 0.3s ease;
}

.content-actions button:hover {
  background: #ffe4ec;
  transform: scale(1.05);
}

.like-btn.liked {
  background: #ff6b9d;
}

.comments-section {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 2px solid #ffe4ec;
}

.comments-list {
  margin-bottom: 16px;
}

.comment {
  background: #fff9fa;
  padding: 12px;
  border-radius: 12px;
  margin-bottom: 8px;
}

.comment-author {
  font-weight: 600;
  color: #ff6b9d;
  margin-right: 8px;
}

.comment-content {
  color: #666;
}

.add-comment {
  display: flex;
  gap: 12px;
}

.add-comment input {
  flex: 1;
  padding: 12px 16px;
  border: 2px solid #ffe4ec;
  border-radius: 20px;
  font-size: 14px;
  color: #ff6b9d;
  outline: none;
  transition: all 0.3s ease;
}

.add-comment input:focus {
  border-color: #ff8fab;
}

.add-comment button {
  background: linear-gradient(135deg, #ff6b9d 0%, #ff8fab 100%);
  color: white;
  border: none;
  padding: 12px 24px;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.add-comment button:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(255, 107, 157, 0.3);
}
</style>
