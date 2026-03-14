# AI RAG Agent Frontend

基于Vue3 + TypeScript + Vite的前端项目，提供两个AI应用界面。

## 功能特性

- 主页：应用切换入口
- Tell Me：智能对话助手，支持SSE实时流式响应
- AI 智能体：强大的AI智能体，支持SSE实时流式响应

## 技术栈

- Vue 3
- TypeScript
- Vite
- Vue Router
- Axios
- SSE (Server-Sent Events)

## 安装依赖

```bash
npm install
```

## 开发

```bash
npm run dev
```

## 构建

```bash
npm run build
```

## 接口配置

后端接口地址：`http://localhost:8123/api`

已在vite.config.ts中配置代理，开发环境无需修改。

## 页面说明

### 主页 (/)
- 显示两个应用卡片
- 点击卡片进入对应应用

### Tell Me (/tell-me)
- 聊天室界面
- 自动生成聊天室ID
- 用户消息在右侧，AI消息在左侧
- 支持SSE实时流式响应
- 接口：`/api/ai/love_app/chat/sse`

### AI 智能体 (/ai-agent)
- 聊天室界面
- 用户消息在右侧，AI消息在左侧
- 支持SSE实时流式响应
- 接口：`/api/ai/manus/chat`
