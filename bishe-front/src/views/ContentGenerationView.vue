<template>
  <div class="content-generation">
    <div class="header">
      <button class="back-btn" @click="goBack">← 返回</button>
      <h1>内容生成</h1>
    </div>
    <div class="upload-section">
      <h2>上传素材</h2>
      <div class="upload-area" @click="triggerFileUpload" @dragover.prevent @drop.prevent="handleDrop">
        <input type="file" multiple ref="fileInput" @change="handleFileUpload" style="display: none" />
        <div class="upload-icon">📁</div>
        <p>点击或拖拽上传图片、视频等素材</p>
      </div>
      <div v-if="uploadedFiles.length > 0" class="uploaded-files">
        <h3>已上传素材</h3>
        <div class="file-list">
          <div v-for="(file, index) in uploadedFiles" :key="index" class="file-item">
            <span class="file-name">{{ file.name }}</span>
            <button class="remove-btn" @click="removeFile(index)">×</button>
          </div>
        </div>
      </div>
    </div>
    <div class="generation-section">
      <h2>生成设置</h2>
      <div class="settings">
        <div class="setting-item">
          <label>内容类型</label>
          <select v-model="contentType">
            <option value="image">图文</option>
            <option value="video">短视频</option>
          </select>
        </div>
        <div class="setting-item">
          <label>剪辑风格</label>
          <select v-model="editStyle">
            <option value="cinematic">电影感</option>
            <option value="vlog">Vlog风格</option>
            <option value="dynamic">动感</option>
          </select>
        </div>
        <div class="setting-item">
          <label>场景标注</label>
          <input type="checkbox" v-model="enableSceneAnnotation" />
          <span>启用场景化信息标注</span>
        </div>
      </div>
      <button class="generate-btn" @click="generateContent" :disabled="loading || uploadedFiles.length === 0">
          {{ loading ? '生成中...' : '生成内容' }}
        </button>
        <div v-if="error" class="error-message">
          {{ error }}
        </div>
        <p v-if="publishHint" class="publish-hint">{{ publishHint }}</p>
    </div>
    <div v-if="generatedContent" class="result-section">
      <h2>生成结果</h2>
      <div class="result-content">
        <div v-if="generatedContent.type === 'image'" class="image-result">
          <img :src="generatedContent.url" alt="生成的图片" />
        </div>
        <div v-else-if="generatedContent.type === 'video'" class="video-result">
          <video controls :src="generatedContent.url"></video>
        </div>
        <div class="scene-annotations" v-if="generatedContent.annotations && generatedContent.annotations.length > 0">
          <h3>场景标注</h3>
          <ul>
            <li v-for="(annotation, index) in generatedContent.annotations" :key="index">
              {{ annotation }}
            </li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { contentApi } from '@/config/ugc-api'

interface FileItem {
  name: string
  type: string
  size: number
  file: File
}

interface GeneratedContent {
  type: 'image' | 'video'
  url: string
  annotations?: string[]
}

const router = useRouter()
const fileInput = ref<HTMLInputElement>()
const uploadedFiles = ref<FileItem[]>([])
const contentType = ref<'image' | 'video'>('image')
const editStyle = ref<string>('cinematic')
const enableSceneAnnotation = ref<boolean>(true)
const generatedContent = ref<GeneratedContent | null>(null)
const loading = ref<boolean>(false)
const error = ref<string | null>(null)
const publishHint = ref<string>('')

const goBack = () => {
  router.push('/')
}

const triggerFileUpload = () => {
  fileInput.value?.click()
}

const handleFileUpload = (event: Event) => {
  const target = event.target as HTMLInputElement
  if (target.files) {
    addFiles(Array.from(target.files))
  }
}

const handleDrop = (event: DragEvent) => {
  if (event.dataTransfer?.files) {
    addFiles(Array.from(event.dataTransfer.files))
  }
}

const addFiles = (files: File[]) => {
  for (const file of files) {
    uploadedFiles.value.push({
      name: file.name,
      type: file.type,
      size: file.size,
      file
    })
  }
}

const removeFile = (index: number) => {
  uploadedFiles.value.splice(index, 1)
}

const generateContent = async () => {
  if (uploadedFiles.value.length === 0) {
    error.value = '请先上传素材'
    return
  }

  loading.value = true
  error.value = null
  publishHint.value = ''

  try {
    const files = uploadedFiles.value.map((item) => item.file)
    const uploadResponse = await contentApi.uploadFiles(files)
    const fileIds = uploadResponse.data?.data?.fileIds as string[]
    if (!fileIds?.length) {
      throw new Error("上传未返回 fileIds")
    }
    const generateResponse = await contentApi.generateContent({
      fileIds,
      contentType: contentType.value,
      editStyle: editStyle.value,
      enableSceneAnnotation: enableSceneAnnotation.value
    })

    const content = generateResponse.data.data
    generatedContent.value = {
      type: content.type,
      url: content.url,
      annotations: content.annotations
    }
    publishHint.value =
      content.status === 'approved'
        ? '当前为自动过审模式：内容已出现在「探索发现」推荐流。'
        : '内容已进入待审核：请在「社区管理 → 内容审核」通过后，用户方可在「探索发现」中看到。'
  } catch (err) {
    error.value = '生成内容失败，请重试'
    console.error('生成内容失败:', err)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.content-generation {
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

h3 {
  font-size: 16px;
  color: #ff6b9d;
  margin: 16px 0 12px 0;
}

.upload-section,
.generation-section,
.result-section {
  background: white;
  border-radius: 20px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 4px 16px rgba(255, 107, 157, 0.1);
}

.upload-area {
  border: 3px dashed #ffb6c1;
  border-radius: 16px;
  padding: 48px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #fff9fa;
}

.upload-area:hover {
  border-color: #ff8fab;
  background: #fff5f7;
}

.upload-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.upload-area p {
  color: #ffb6c1;
  margin: 0;
}

.uploaded-files {
  margin-top: 24px;
}

.file-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.file-item {
  background: #fff5f7;
  padding: 12px 16px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  gap: 12px;
  border: 1px solid #ffe4ec;
}

.file-name {
  color: #ff6b9d;
  font-size: 14px;
}

.remove-btn {
  background: #ff6b9d;
  color: white;
  border: none;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  cursor: pointer;
  font-size: 16px;
  line-height: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.3s ease;
}

.remove-btn:hover {
  background: #e55a8b;
}

.settings {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.setting-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.setting-item label {
  color: #ff6b9d;
  font-weight: 500;
  font-size: 14px;
}

.setting-item select {
  padding: 12px 16px;
  border: 2px solid #ffe4ec;
  border-radius: 12px;
  font-size: 14px;
  color: #ff6b9d;
  background: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.setting-item select:hover,
.setting-item select:focus {
  border-color: #ff8fab;
  outline: none;
}

.setting-item input[type="checkbox"] {
  width: 20px;
  height: 20px;
  accent-color: #ff6b9d;
  cursor: pointer;
}

.setting-item span {
  color: #ff6b9d;
}

.generate-btn {
  background: linear-gradient(135deg, #ff6b9d 0%, #ff8fab 100%);
  color: white;
  border: none;
  padding: 16px 32px;
  border-radius: 24px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  width: 100%;
  box-shadow: 0 4px 12px rgba(255, 107, 157, 0.3);
}

.generate-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(255, 107, 157, 0.4);
}

.generate-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.error-message {
  color: #e55a8b;
  margin-top: 16px;
  text-align: center;
  font-weight: 500;
}

.publish-hint {
  margin-top: 12px;
  font-size: 14px;
  color: #c94f7c;
  line-height: 1.5;
  text-align: center;
}

.result-content {
  margin-top: 16px;
}

.image-result img,
.video-result video {
  max-width: 100%;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(255, 107, 157, 0.2);
}

.scene-annotations ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.scene-annotations li {
  background: #fff5f7;
  padding: 12px 16px;
  border-radius: 12px;
  margin-bottom: 8px;
  color: #ff6b9d;
  border-left: 4px solid #ff8fab;
}
</style>
