# AI-RAG-Agent

基于大语言模型构建的智能 RAG 对话与多智能体平台，采用前后端分离架构，实现「自然语言描述 → RAG 知识检索 → 工具调用 → 多步推理智能体」的全流程能力。支持用户通过文字需求快速获得恋爱咨询对话、知识库检索问答、网页搜索/抓取/文件操作/终端执行等多类型能力，并配套实时对话、对话记忆、应用级智能体（OpenManus）、MCP 扩展等功能，覆盖从需求到可执行任务的全链路场景。

**访问链接**：支持本地部署，默认 `http://localhost:8123/api`（可配置公网域名后替换为实际访问地址）。

- **前端**：Vue 3、TypeScript、Vite、Vue Router、Axios
- **后端**：Spring Boot 3.4（Java 21）、Spring AI、PostgreSQL + pgvector、Kryo（对话记忆）
- **AI 服务**：阿里云 DashScope SDK（通义千问）

**核心实现**：

- **前后端开发**：前端实现响应式界面与流式展示；后端基于 Spring Boot + Spring AI 落地对话、RAG 检索与智能体能力。
- **AI 能力落地**：支持恋爱咨询对话、RAG 知识库检索、多工具调用（搜索/爬虫/文件/终端/PDF）及 MCP 扩展，通过智能路由（查询重写、按 status 过滤检索）匹配需求，SSE 流式返回生成内容并持久化对话记忆。
- **智能体编排**：用 ReAct（Think-Act）模式搭建多步推理智能体，BaseAgent 状态机 + 步骤上限控制，OpenManus 可自主选工具、分解任务并调用终止工具结束，保障任务可控完成。
- **功能模块**：落地实时对话（同步/流式）、对话记忆（文件持久化）、RAG 检索、应用管理（LoveApp / OpenManus 接口）、Knife4j API 文档等核心功能。
- **性能与扩展**：通过 pgvector HNSW 索引、MCP 多服务接入、工具集中注册，支撑多会话与长对话；可按需扩展新工具与 MCP 服务。

**项目亮点**：

1. **全流程自动化**：从自然语言需求到 RAG 检索、工具执行与多步智能体的一体化能力，一条链路打通对话与任务执行。
2. **流式体验**：AI 生成过程通过 SSE 流式展示，响应逐字输出，等待感知时长显著缩短。
3. **质量与可扩展闭环**：ReAct 多步推理与终止控制保证任务有界完成；MCP + 多工具扩展便于接入高德地图、图搜等能力，满足从对话到落地的可扩展闭环。

---

## 一、项目概述

| 项目属性 | 说明 |
|---------|------|
| **技术栈** | Java 21、Spring Boot 3.4、Spring AI、阿里云 DashScope、PostgreSQL + pgvector |
| **主要能力** | 大模型对话、RAG 知识库检索、工具调用（搜索/爬虫/文件/终端/PDF）、MCP 客户端、ReAct 智能体 |
| **应用场景** | 恋爱心理咨询（LoveApp）、通用任务智能体（OpenManus） |

---

## 二、项目结构

```
AI-RAG-agent/
├── src/main/java/com/org/airagagent/
│   ├── AiRagAgentApplication.java     # 启动类
│   ├── agent/                         # 智能体
│   │   ├── BaseAgent.java             # 抽象基类：状态、步骤循环、流式输出
│   │   ├── ReActAgent.java            # ReAct：think → act 循环
│   │   ├── ToolCallAgent.java         # 工具调用实现（think/act）
│   │   ├── OpenManus.java             # 仿 OpenManus 超级智能体
│   │   └── model/AgentState.java      # 状态枚举：IDLE/RUNNING/FINISHED/ERROR
│   ├── app/
│   │   └── LoveApp.java               # 恋爱咨询应用：对话、RAG、工具、MCP
│   ├── controller/
│   │   ├── AiController.java          # AI 对话与智能体 HTTP/SSE 接口
│   │   └── HealthController.java      # 健康检查
│   ├── config/
│   │   └── CorsConfig.java            # 跨域配置
│   ├── rag/                           # RAG 与向量存储
│   │   ├── LoveAppDocumentLoader.java # Markdown 文档加载与元数据
│   │   ├── LoveAppVectorStoreConfig.java   # 内存向量库（SimpleVectorStore）
│   │   ├── PgVectorVectorStoreConfig.java  # pgvector 向量库
│   │   ├── LoveAppRagCustomAdvisorFactory.java  # 自定义 RAG Advisor（按 status 过滤）
│   │   ├── LoveAppContextualQueryAugmenterFactory.java
│   │   ├── LoveAppRagCloudAdvisorConfig.java
│   │   ├── MyTokenTextSplitter.java   # 自定义文本切分
│   │   ├── MyKeywordEnricher.java     # 关键词元信息增强
│   │   └── QueryRewriter.java         # 查询重写
│   ├── chatmemory/
│   │   └── FileBasedChatMemory.java   # 基于文件的对话记忆（Kryo 序列化）
│   ├── advisor/
│   │   ├── MyLoggerAdvisor.java       # 日志 Advisor
│   │   └── ReReadingAdvisor.java
│   ├── tools/                         # 工具集
│   │   ├── ToolRegistration.java      # 工具统一注册
│   │   ├── FileOperationTool.java     # 读/写文件
│   │   ├── WebSearchTool.java         # 百度搜索
│   │   ├── WebScrapingTool.java       # 网页抓取（Jsoup）
│   │   ├── ResourceDownloadTool.java  # 资源下载
│   │   ├── TerminalOperationTool.java # 终端命令执行
│   │   ├── PDFGenerationTool.java     # PDF 生成（iText）
│   │   └── TerminateTool.java         # 终止智能体
│   ├── constant/
│   │   └── FileConstant.java          # 文件路径等常量
│   └── demo/
│       └── invoke/                    # 示例与测试用调用
├── src/main/resources/
│   ├── application.yml                # 主配置（端口、pgvector、MCP、Knife4j）
│   ├── application-local.yml          # 本地配置（数据源、DashScope API Key、搜索 API Key）
│   ├── mcp-servers.json               # MCP 服务配置（高德地图、图搜等）
│   └── document/*.md                  # RAG 知识库 Markdown 文档
├── chat-memory/                       # 对话记忆持久化目录（运行时生成）
├── image-search-mcp-server/           # 图搜 MCP 服务子项目
├── AI-RAG-agent-frontend/             # 前端项目
└── pom.xml
```

---

## 三、核心模块说明

### 3.1 智能体（agent）

- **BaseAgent**：抽象基类，管理 `AgentState`、最大步数、消息列表；提供 `run()` 与 `runStream()`（SSE）。
- **ReActAgent**：实现 ReAct 模式，每步执行 `think()` → `act()`。
- **ToolCallAgent**：基于 Spring AI `ToolCallingManager` 与 DashScope 的 `withProxyToolCalls(true)`，在 think 中发起工具调用，在 act 中执行并写回上下文。
- **OpenManus**：继承 `ToolCallAgent`，面向“通用任务”，可多步选工具、分解任务，并通过 `terminate` 工具结束。

### 3.2 恋爱咨询应用（LoveApp）

- **对话**：同步 `doChat`、流式 `doChatByStream`，使用 `QueryRewriter` 做查询重写。
- **记忆**：`FileBasedChatMemory`（按 `chatId` 持久化到 `chat-memory/*.kryo`）。
- **RAG**：可挂载 `QuestionAnswerAdvisor` 或 `LoveAppRagCustomAdvisorFactory` 创建的 Advisor（按 `status` 过滤，如「已婚」）。
- **工具**：`doChatWithTools` 使用本机注册的 `ToolCallback[]`。
- **MCP**：`doChatWithMcp` 使用 `ToolCallbackProvider` 接入 MCP 服务（如高德、图搜）。

### 3.3 RAG 与向量存储

- **文档**：`LoveAppDocumentLoader` 从 `classpath:document/*.md` 加载，从文件名提取 `status` 等元数据。
- **向量库**：  
  - 内存：`LoveAppVectorStoreConfig`（SimpleVectorStore + MyKeywordEnricher）。  
  - 持久化：`PgVectorVectorStoreConfig`（pgvector，HNSW、COSINE_DISTANCE，表名 `vector_store`）。
- **检索**：`LoveAppRagCustomAdvisorFactory` 按 `status` 过滤、相似度阈值与 topK 构建 `RetrievalAugmentationAdvisor`。

### 3.4 工具（tools）

| 工具 | 说明 |
|------|------|
| FileOperationTool | 读文件、写文件 |
| WebSearchTool | 百度搜索（依赖 search-api.api-key） |
| WebScrapingTool | 网页内容抓取 |
| ResourceDownloadTool | 按 URL 下载资源并保存 |
| TerminalOperationTool | 执行终端命令 |
| PDFGenerationTool | 根据内容生成 PDF |
| TerminateTool | 结束智能体对话 |

统一在 `ToolRegistration#allTools()` 中注册为 `ToolCallback[]`。

### 3.5 MCP

- 使用 `spring-ai-mcp-client-spring-boot-starter`，通过 `mcp-servers.json` 配置 stdio 方式连接的 MCP 服务（如高德地图、image-search-mcp-server）。
- 配置入口：`application.yml` 中 `spring.ai.mcp.client.stdio.servers-configuration`。

---

## 四、API 接口

- **基础路径**：`/api`（context-path）
- **文档**：Knife4j `/api/doc.html`，OpenAPI `/api/v3/api-docs`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/ai/love_app/chat/sync | 恋爱咨询同步对话，参数：message, chatId |
| GET | /api/ai/love_app/chat/sse | 恋爱咨询流式对话（SSE），参数：message, chatId |
| GET | /api/ai/manus/chat | OpenManus 智能体流式对话（SSE），参数：message |

---

## 五、配置说明

### 5.1 本地配置（application-local.yml）

建议在 `application-local.yml` 中配置（勿提交敏感信息）：

- **数据源**：`spring.datasource.*`（使用 pgvector 时必填）
- **DashScope**：`spring.ai.dashscope.api-key`、`spring.ai.dashscope.chat.options.model`（如 qwen-plus）
- **搜索 API**：`search-api.api-key`（WebSearchTool 使用的百度搜索 Key）

### 5.2 向量库（application.yml）

- pgvector：`spring.ai.vectorstore.pgvector`（index-type、dimensions、distance-type 等）。
- 若仅用内存向量库，可不配数据源并排除 `PgVectorStoreAutoConfiguration`（当前启动类已排除）。

### 5.3 MCP（mcp-servers.json）

- 按需配置各 MCP 的 `command`、`args`、`env`（如 API Key）。
- 本地图搜服务示例：通过 `java -jar image-search-mcp-server.jar` 等方式启动并在 json 中配置。

---

## 六、运行与构建

```bash
# 编译
mvn clean compile

# 运行（需先配置 application-local.yml）
mvn spring-boot:run

# 测试
mvn test
```

- 默认端口：`8123`，应用上下文：`/api`。
- 使用 pgvector 时需先准备 PostgreSQL 及数据库，并确保表由 `initializeSchema(true)` 创建或已手动建表。

---

## 七、测试

- 测试类位于 `src/test/java`，覆盖 LoveApp、OpenManus、RAG 文档加载、向量存储、各 Tool 等。
- 运行：`mvn test`。

---

## 八、依赖概览

- **Spring Boot** 3.4、**Spring AI**（Alibaba Starter、pgvector、MCP Client、Markdown Reader）
- **阿里云**：dashscope-sdk-java、spring-ai-alibaba-starter
- **向量与检索**：spring-ai-pgvector-store、PostgreSQL、JDBC
- **工具与扩展**：Jsoup、iText（PDF）、Hutool、Kryo（对话记忆）、Knife4j、jsonschema-generator

---

## 九、文档与知识库

- RAG 使用的 Markdown 文档放在 `src/main/resources/document/`，文件名会参与元数据解析（如 status）。
- 项目文档以此 README 为主；更细的架构与流程说明见 [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)。

---

*最后更新：根据当前代码库整理。*
