<template>
  <div class="chat-container">
    <div class="chat-header">
      <button class="back-btn" @click="goBack">← 返回</button>
      <div class="bear-container">
        <svg class="pink-bear" viewBox="0 0 100 100" xmlns="http://www.w3.org/2000/svg">
          <ellipse class="bear-ear-left" cx="25" cy="25" rx="15" ry="15" fill="#ffb6c1"/>
          <ellipse class="bear-ear-right" cx="75" cy="25" rx="15" ry="15" fill="#ffb6c1"/>
          <ellipse class="bear-face" cx="50" cy="55" rx="35" ry="30" fill="#ff8fab"/>
          <ellipse class="bear-eye-left" cx="38" cy="50" rx="6" ry="7" fill="#4a4a4a"/>
          <ellipse class="bear-eye-right" cx="62" cy="50" rx="6" ry="7" fill="#4a4a4a"/>
          <ellipse class="bear-eye-shine-left" cx="40" cy="48" rx="2" ry="2" fill="white"/>
          <ellipse class="bear-eye-shine-right" cx="64" cy="48" rx="2" ry="2" fill="white"/>
          <ellipse class="bear-nose" cx="50" cy="62" rx="8" ry="5" fill="#ff6b9d"/>
          <ellipse class="bear-cheek-left" cx="28" cy="62" rx="6" ry="4" fill="#ffb6c1" opacity="0.6"/>
          <ellipse class="bear-cheek-right" cx="72" cy="62" rx="6" ry="4" fill="#ffb6c1" opacity="0.6"/>
          <path class="bear-mouth" d="M 42 68 Q 50 75 58 68" stroke="#ff6b9d" stroke-width="2" fill="none" stroke-linecap="round"/>
        </svg>
      </div>
      <h1>Tell Me</h1>
      <div class="chat-info">
        <span class="chat-id">聊天室ID: {{ chatId }}</span>
      </div>
    </div>
    
    <div class="chat-messages" ref="messagesContainer">
      <div 
        v-for="message in messages" 
        :key="message.id" 
        :class="['message', message.role]"
      >
        <div class="message-content">
          <div class="message-text">{{ message.content }}</div>
          <div class="message-time">{{ formatTime(message.timestamp) }}</div>
        </div>
      </div>
      <div v-if="isTyping" class="message assistant typing">
        <div class="message-content">
          <div class="typing-indicator">
            <span></span>
            <span></span>
            <span></span>
          </div>
        </div>
      </div>
    </div>
    
    <div class="chat-input">
      <textarea 
        v-model="inputMessage" 
        @keydown.enter.prevent="sendMessage"
        placeholder="输入您的消息..."
        rows="1"
        ref="textareaRef"
      ></textarea>
      <button 
        class="send-btn" 
        @click="sendMessage" 
        :disabled="!inputMessage.trim() || isTyping"
      >
        发送
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { generateChatId, formatTime } from '@/utils/helpers'
import { API } from '@/config/api'
import type { Message } from '@/types'

const router = useRouter()
const chatId = ref<string>('')
const messages = ref<Message[]>([])
const inputMessage = ref<string>('')
const isTyping = ref<boolean>(false)
const messagesContainer = ref<HTMLElement>()
const textareaRef = ref<HTMLTextAreaElement>()
let eventSource: EventSource | null = null

onMounted(() => {
  chatId.value = generateChatId()
})

onUnmounted(() => {
  if (eventSource) {
    eventSource.close()
  }
})

const goBack = () => {
  router.push('/')
}

const scrollToBottom = async () => {
  await nextTick()
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

const sendMessage = () => {
  const message = inputMessage.value.trim()
  if (!message || isTyping.value) return

  const userMessage: Message = {
    id: `msg_${Date.now()}`,
    role: 'user',
    content: message,
    timestamp: Date.now()
  }

  messages.value.push(userMessage)
  inputMessage.value = ''
  isTyping.value = true
  scrollToBottom()

  if (textareaRef.value) {
    textareaRef.value.style.height = 'auto'
  }

  sendToAI(message)
}

const sendToAI = (message: string) => {
  if (eventSource) {
    eventSource.close()
  }

  const aiMessageId = `msg_${Date.now() + 1}`
  const aiMessage: Message = {
    id: aiMessageId,
    role: 'assistant',
    content: '',
    timestamp: Date.now()
  }
  messages.value.push(aiMessage)
  
  // 获取消息在数组中的索引，用于后续更新
  const messageIndex = messages.value.length - 1

  const url = `${API.LOVE_APP_SSE}?message=${encodeURIComponent(message)}&chatId=${chatId.value}`
  console.log('SSE URL:', url)
  eventSource = new EventSource(url)

  eventSource.onopen = () => {
    console.log('SSE connection opened')
  }

  eventSource.onmessage = async (event) => {
    let data = event.data
    console.log('SSE raw data received:', data, 'Type:', typeof data)
    
    // 处理可能的data:前缀（虽然EventSource通常会自动处理）
    if (typeof data === 'string' && data.startsWith('data:')) {
      data = data.substring(5).trim()
    }
    
    // 检查是否是结束标记
    if (!data || data === '[DONE]' || data.trim() === '[DONE]') {
      console.log('SSE stream ended')
      isTyping.value = false
      if (eventSource) {
        eventSource.close()
      }
      return
    }
    
    // 更新消息内容，通过替换数组元素确保Vue响应式更新
    if (messages.value[messageIndex]) {
      const currentMessage = messages.value[messageIndex]
      const updatedMessage: Message = {
        ...currentMessage,
        content: currentMessage.content + data
      }
      
      // 替换数组元素，确保Vue检测到变化
      messages.value[messageIndex] = updatedMessage
      
      console.log('Updated message content:', {
        index: messageIndex,
        oldLength: currentMessage.content.length,
        newLength: updatedMessage.content.length,
        newContent: updatedMessage.content.substring(0, 50) + '...'
      })
      
      // 强制触发响应式更新和DOM更新
      await nextTick()
      scrollToBottom()
    } else {
      console.warn('Message index not found:', messageIndex)
    }
  }

  eventSource.onerror = (error) => {
    console.error('SSE error:', error)
    isTyping.value = false
    if (eventSource) {
      eventSource.close()
    }
  }

  eventSource.addEventListener('close', () => {
    console.log('SSE close event')
    isTyping.value = false
    if (eventSource) {
      eventSource.close()
    }
  })

  eventSource.addEventListener('end', () => {
    console.log('SSE end event')
    isTyping.value = false
    if (eventSource) {
      eventSource.close()
    }
  })
}
</script>

<style scoped>
.chat-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: linear-gradient(180deg, #fff5f7 0%, #ffe4ec 100%);
}

.chat-header {
  background: linear-gradient(135deg, #ff6b9d 0%, #ff8fab 100%);
  color: white;
  padding: 18px 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 4px 16px rgba(255, 107, 157, 0.2);
  position: relative;
}

.chat-header::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
}

.back-btn {
  background: rgba(255, 255, 255, 0.25);
  border: none;
  color: white;
  padding: 10px 20px;
  border-radius: 24px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.35);
  transform: translateX(-3px);
}

.bear-container {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 50px;
  height: 50px;
}

.pink-bear {
  width: 50px;
  height: 50px;
  animation: bearBounce 2s ease-in-out infinite;
  filter: drop-shadow(0 2px 4px rgba(255, 107, 157, 0.3));
}

@keyframes bearBounce {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  25% {
    transform: translateY(-3px) rotate(-3deg);
  }
  50% {
    transform: translateY(0) rotate(0deg);
  }
  75% {
    transform: translateY(-3px) rotate(3deg);
  }
}

.pink-bear:hover {
  animation: bearWave 0.5s ease-in-out infinite;
}

@keyframes bearWave {
  0%, 100% {
    transform: rotate(0deg);
  }
  25% {
    transform: rotate(-8deg);
  }
  75% {
    transform: rotate(8deg);
  }
}

.bear-ear-left,
.bear-ear-right {
  animation: earWiggle 3s ease-in-out infinite;
}

.bear-ear-left {
  animation-delay: 0s;
}

.bear-ear-right {
  animation-delay: 1.5s;
}

@keyframes earWiggle {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}

.bear-eye-left,
.bear-eye-right {
  animation: eyeBlink 4s ease-in-out infinite;
}

.bear-eye-left {
  animation-delay: 0s;
}

.bear-eye-right {
  animation-delay: 0s;
}

@keyframes eyeBlink {
  0%, 45%, 55%, 100% {
    transform: scaleY(1);
  }
  50% {
    transform: scaleY(0.1);
  }
}

.chat-header h1 {
  font-size: 22px;
  margin: 0;
  flex: 1;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.chat-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.chat-id {
  font-size: 12px;
  background: rgba(255, 255, 255, 0.25);
  padding: 6px 16px;
  border-radius: 20px;
  font-weight: 500;
  backdrop-filter: blur(10px);
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 24px 20px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.chat-messages::-webkit-scrollbar-track {
  background: transparent;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: rgba(255, 107, 157, 0.2);
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 107, 157, 0.3);
}

.message {
  display: flex;
  max-width: 75%;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message.assistant {
  align-self: flex-start;
}

.message.user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message-content {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.message.assistant .message-content {
  align-items: flex-start;
}

.message.user .message-content {
  align-items: flex-end;
}

.message-text {
  padding: 16px 20px;
  border-radius: 24px;
  line-height: 1.6;
  word-wrap: break-word;
  white-space: pre-wrap;
  font-size: 15px;
  box-shadow: 0 2px 8px rgba(255, 107, 157, 0.1);
}

.message.assistant .message-text {
  background: white;
  color: #4a4a4a;
  border-bottom-left-radius: 8px;
  border: 1px solid rgba(255, 107, 157, 0.1);
}

.message.user .message-text {
  background: linear-gradient(135deg, #ff6b9d 0%, #ff8fab 100%);
  color: white;
  border-bottom-right-radius: 8px;
  box-shadow: 0 4px 12px rgba(255, 107, 157, 0.25);
}

.message-time {
  font-size: 11px;
  color: #ffb6c1;
  padding: 0 4px;
  font-weight: 500;
}

.typing-indicator {
  display: flex;
  gap: 6px;
  padding: 16px 20px;
  background: white;
  border-radius: 24px;
  border-bottom-left-radius: 8px;
  box-shadow: 0 2px 8px rgba(255, 107, 157, 0.1);
  border: 1px solid rgba(255, 107, 157, 0.1);
}

.typing-indicator span {
  width: 10px;
  height: 10px;
  background: linear-gradient(135deg, #ff6b9d 0%, #ff8fab 100%);
  border-radius: 50%;
  animation: typing 1.4s infinite ease-in-out;
}

.typing-indicator span:nth-child(1) {
  animation-delay: 0s;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.6;
  }
  30% {
    transform: translateY(-10px);
    opacity: 1;
  }
}

.chat-input {
  background: white;
  padding: 20px 24px;
  display: flex;
  gap: 16px;
  border-top: 1px solid rgba(255, 107, 157, 0.1);
  box-shadow: 0 -4px 16px rgba(255, 107, 157, 0.08);
}

.chat-input textarea {
  flex: 1;
  border: 2px solid rgba(255, 107, 157, 0.15);
  border-radius: 28px;
  padding: 14px 24px;
  font-size: 15px;
  resize: none;
  outline: none;
  font-family: inherit;
  max-height: 120px;
  min-height: 48px;
  transition: all 0.3s ease;
  background: #fff9fa;
}

.chat-input textarea:focus {
  border-color: #ff6b9d;
  background: white;
  box-shadow: 0 0 0 4px rgba(255, 107, 157, 0.1);
}

.chat-input textarea::placeholder {
  color: #ffb6c1;
}

.send-btn {
  background: linear-gradient(135deg, #ff6b9d 0%, #ff8fab 100%);
  color: white;
  border: none;
  padding: 14px 32px;
  border-radius: 28px;
  cursor: pointer;
  font-size: 15px;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(255, 107, 157, 0.3);
}

.send-btn:hover:not(:disabled) {
  transform: scale(1.05);
  box-shadow: 0 6px 20px rgba(255, 107, 157, 0.4);
}

.send-btn:active:not(:disabled) {
  transform: scale(0.98);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  box-shadow: none;
}

@media (max-width: 768px) {
  .chat-header {
    padding: 14px 16px;
  }

  .chat-header h1 {
    font-size: 18px;
  }

  .chat-messages {
    padding: 16px 12px;
  }

  .message {
    max-width: 85%;
  }

  .message-text {
    padding: 12px 16px;
    font-size: 14px;
  }

  .chat-input {
    padding: 16px;
    gap: 12px;
  }

  .chat-input textarea {
    padding: 12px 18px;
    font-size: 14px;
  }

  .send-btn {
    padding: 12px 24px;
    font-size: 14px;
  }
}
</style>
