# 基于沉浸式交互的本地生活服务 UGC 平台

基于大语言模型构建的智能本地生活服务 UGC 平台，采用前后端分离架构，实现「内容生成 → 内容消费与发现 → 本地服务转化 → 用户与社区管理 → AI 对话」的全流程能力。支持用户通过图文、短视频等形式生成沉浸式内容，实现场景化信息标注，并基于用户偏好智能推荐本地服务，同时提供 AI 对话功能增强用户体验。

**访问链接**：支持本地部署，默认 `http://localhost:8123/api`（可配置公网域名后替换为实际访问地址）。

- **前端**：Vue 3、TypeScript、Vite、Vue Router、Axios
- **后端**：Spring Boot 3.4（Java 21）、Spring AI、内存存储（可扩展为数据库）阿里云COS 
- **AI 服务**：阿里云 DashScope SDK（通义千问）

**核心实现**：

- **前后端开发**：前端实现响应式界面与沉浸式交互；后端基于 Spring Boot + Spring AI 落地内容管理、服务推荐与 AI 对话能力。
- **内容生成**：支持图文、短视频等形式，自动生成沉浸式剪辑效果，实现场景化信息标注。
- **内容消费与发现**：实现个性化推荐、沉浸式体验以及社交化内容互动功能。
- **本地生活服务转化**：包括商家服务对接与个性化本地服务推荐，基于用户浏览的 UGC 内容偏好，系统智能推荐关联本地服务。
- **用户与社区管理**：包括用户管理和 UGC 内容审核与质量管控功能。
- **AI 对话**：提供智能对话功能，增强用户体验。

**项目亮点**：

1. **沉浸式交互**：通过视觉效果和动画，提供更加直观、生动的用户体验。
2. **AI 集成**：整合 AI 对话功能，提供智能交互体验。
3. **内容与服务结合**：实现从内容到服务的无缝转化，提高服务转化率。
4. **个性化推荐**：基于用户行为和内容偏好，提供个性化的内容和服务推荐。
5. **实时反馈**：操作后及时给予反馈，增强用户信心。

***

## 一、项目概述

| 项目属性     | 说明                                                      |
| -------- | ------------------------------------------------------- |
| **技术栈**  | Java 21、Spring Boot 3.4、Spring AI、Vue 3、TypeScript、Vite |
| **主要能力** | 内容生成、内容消费与发现、本地生活服务转化、用户与社区管理、AI 对话                     |
| **应用场景** | 本地生活服务、内容创作与分享、社区互动、智能推荐                                |

***

## 二、项目结构

```
bishe-back/
├── bishe-front/                       # 前端项目
│   ├── src/
│   │   ├── config/
│   │   │   ├── api.ts                 # AI API 配置
│   │   │   └── ugc-api.ts              # UGC 相关 API 配置
│   │   ├── styles/
│   │   │   └── common-styles.css      # 公共样式
│   │   ├── types/
│   │   │   └── index.ts               # TypeScript 类型定义
│   │   ├── utils/
│   │   │   ├── helpers.ts             # 工具函数
│   │   │   └── request.ts             # 请求封装
│   │   ├── views/
│   │   │   ├── AiAgent.vue            # AI 对话视图
│   │   │   ├── ContentConsumptionView.vue  # 内容消费视图
│   │   │   ├── ContentGenerationView.vue   # 内容生成视图
│   │   │   ├── Home.vue               # 首页视图
│   │   │   ├── LocalServicesView.vue  # 本地服务视图
│   │   │   ├── TellMe.vue             # 临时视图
│   │   │   └── UserManagementView.vue # 用户管理视图
│   │   ├── App.vue                    # 应用根组件
│   │   ├── main.ts                    # 应用入口
│   │   ├── style.css                  # 全局样式
│   │   └── vite-env.d.ts              # Vite 环境类型声明
│   ├── .gitignore
│   ├── README.md
│   ├── index.html
│   ├── package-lock.json
│   ├── package.json
│   ├── tsconfig.json
│   ├── tsconfig.node.json
│   └── vite.config.ts
├── src/
│   ├── main/java/com/org/airagagent/
│   │   ├── AiRagAgentApplication.java # 启动类
│   │   ├── agent/                     # 智能体
│   │   │   ├── model/AgentState.java  # 状态枚举
│   │   │   ├── BaseAgent.java         # 抽象基类
│   │   │   ├── OpenManus.java         # 仿 OpenManus 超级智能体
│   │   │   ├── ReActAgent.java        # ReAct 模式智能体
│   │   │   └── ToolCallAgent.java     # 工具调用智能体
│   │   ├── app/
│   │   │   └── LoveApp.java           # 恋爱咨询应用
│   │   ├── chatmemory/
│   │   │   └── FileBasedChatMemory.java # 对话记忆
│   │   ├── config/
│   │   │   ├── CorsConfig.java        # 跨域配置
│   │   │   └── DataSourceConfig.java  # 数据源配置
│   │   ├── constant/
│   │   │   └── FileConstant.java      # 文件常量
│   │   ├── controller/
│   │   │   ├── AiController.java      # AI 控制器
│   │   │   └── HealthController.java  # 健康检查控制器
│   │   ├── demo/invoke/
│   │   │   ├── SpringAiAiInvoke.java  # Spring AI 调用示例
│   │   │   └── TestApiKey.java        # API Key 测试
│   │   ├── rag/                       # RAG 相关
│   │   │   ├── LoveAppContextualQueryAugmenterFactory.java
│   │   │   ├── LoveAppDocumentLoader.java
│   │   │   ├── LoveAppRagCloudAdvisorConfig.java
│   │   │   ├── LoveAppRagCustomAdvisorFactory.java
│   │   │   ├── LoveAppVectorStoreConfig.java
│   │   │   ├── MyKeywordEnricher.java
│   │   │   ├── MyTokenTextSplitter.java
│   │   │   ├── PgVectorVectorStoreConfig.java
│   │   │   └── QueryRewriter.java
│   │   ├── tools/                     # 工具集
│   │   │   ├── FileOperationTool.java
│   │   │   ├── PDFGenerationTool.java
│   │   │   ├── ResourceDownloadTool.java
│   │   │   ├── TerminalOperationTool.java
│   │   │   ├── TerminateTool.java
│   │   │   ├── ToolRegistration.java
│   │   │   ├── WebScrapingTool.java
│   │   │   └── WebSearchTool.java
│   │   └── ugc/                       # UGC 相关
│   │       ├── common/
│   │       │   ├── ApiResponse.java   # API 响应
│   │       │   └── PageResponse.java  # 分页响应
│   │       ├── controller/
│   │       │   ├── ContentController.java  # 内容控制器
│   │       │   ├── ServiceController.java  # 服务控制器
│   │       │   └── UserController.java     # 用户控制器
│   │       ├── dto/                   # 数据传输对象
│   │       │   ├── BookingRequest.java
│   │       │   ├── CommentRequest.java
│   │       │   ├── ContactRequest.java
│   │       │   ├── ContentGenerateRequest.java
│   │       │   ├── LoginRequest.java
│   │       │   └── UserStatusRequest.java
│   │       ├── entity/                # 实体类
│   │       │   ├── Comment.java
│   │       │   ├── Content.java
│   │       │   ├── LocalService.java
│   │       │   ├── Merchant.java
│   │       │   └── User.java
│   │       └── service/               # 服务类
│   │           ├── ContentService.java
│   │           ├── ServiceService.java
│   │           └── UserService.java
│   └── main/resources/
│       ├── document/                  # RAG 知识库文档
│       ├── application.yml            # 应用配置
│       └── mcp-servers.json           # MCP 服务配置
├── chat-memory/                       # 对话记忆目录
├── docs/
│   └── ARCHITECTURE.md                # 架构文档
├── image-search-mcp-server/           # 图搜 MCP 服务
├── .gitattributes
├── .gitignore
├── README.md                          # 项目文档
├── mvnw
├── mvnw.cmd
└── pom.xml
```

***

## 三、核心模块说明

### 3.1 内容生成模块

- **功能**：支持用户上传图片、视频等素材，选择内容类型和剪辑风格，系统自动生成具有沉浸式效果的内容，并可选择启用场景化信息标注。
- **技术实现**：
  - 前端：Vue 3 + TypeScript，实现文件上传、表单交互和结果预览。
  - 后端：Spring Boot，处理文件上传和内容生成逻辑。
- **API接口**：
  - `POST /content/upload`：上传文件
  - `POST /content/generate`：生成内容

### 3.2 内容消费与发现模块

- **功能**：提供个性化推荐内容，支持用户浏览、点赞、评论等社交互动功能，为用户提供沉浸式的内容消费体验。
- **技术实现**：
  - 前端：Vue 3 + TypeScript，使用网格布局展示内容卡片。
  - 后端：Spring Boot，提供内容推荐和社交互动功能。
- **API接口**：
  - `GET /content/recommend`：获取推荐内容
  - `POST /content/like/{id}`：点赞内容
  - `POST /content/unlike/{id}`：取消点赞
  - `POST /content/comment/{id}`：添加评论

### 3.3 本地生活服务转化模块

- **功能**：基于用户的 UGC 内容偏好，智能推荐关联的本地服务，并提供商家服务对接功能，实现内容到服务的转化。
- **技术实现**：
  - 前端：Vue 3 + TypeScript，使用卡片布局展示服务信息。
  - 后端：Spring Boot，提供服务推荐和预约功能。
- **API接口**：
  - `GET /service/recommend`：获取推荐服务
  - `POST /service/book/{id}`：预约服务
  - `GET /service/merchants`：获取商家列表
  - `POST /service/contact/{id}`：联系商家

### 3.4 用户与社区管理模块

- **功能**：负责用户管理和 UGC 内容审核与质量管控，确保平台内容的健康和用户体验的良好。
- **技术实现**：
  - 前端：Vue 3 + TypeScript，使用表格展示用户信息，卡片展示内容信息。
  - 后端：Spring Boot，提供用户管理和内容审核功能。
- **API接口**：
  - `GET /user/list`：获取用户列表
  - `PUT /user/status/{id}`：更新用户状态
  - `GET /content/pending`：获取待审核内容
  - `PUT /content/approve/{id}`：审核通过内容
  - `PUT /content/reject/{id}`：拒绝内容

### 3.5 AI 对话模块

- **功能**：提供智能对话功能，用户可以与 AI 进行实时交互，获取信息和建议。
- **技术实现**：
  - 前端：Vue 3 + TypeScript，使用 SSE（Server-Sent Events）实现实时对话。
  - 后端：Spring Boot，提供 AI 对话服务。
- **API接口**：
  - `GET /ai/manus/chat`：与 AI 进行对话（SSE）

***

## 四、API 接口

- **基础路径**：`/api`（context-path）
- **文档**：Knife4j `/api/doc.html`，OpenAPI `/api/v3/api-docs`

### 4.1 内容相关接口

| 方法   | 路径                        | 说明      |
| ---- | ------------------------- | ------- |
| POST | /api/content/upload       | 上传文件    |
| POST | /api/content/generate     | 生成内容    |
| GET  | /api/content/recommend    | 获取推荐内容  |
| POST | /api/content/like/{id}    | 点赞内容    |
| POST | /api/content/unlike/{id}  | 取消点赞    |
| POST | /api/content/comment/{id} | 添加评论    |
| GET  | /api/content/pending      | 获取待审核内容 |
| PUT  | /api/content/approve/{id} | 审核通过内容  |
| PUT  | /api/content/reject/{id}  | 拒绝内容    |

### 4.2 服务相关接口

| 方法   | 路径                        | 说明     |
| ---- | ------------------------- | ------ |
| GET  | /api/service/recommend    | 获取推荐服务 |
| POST | /api/service/book/{id}    | 预约服务   |
| GET  | /api/service/merchants    | 获取商家列表 |
| POST | /api/service/contact/{id} | 联系商家   |

### 4.3 用户相关接口

| 方法  | 路径                    | 说明     |
| --- | --------------------- | ------ |
| GET | /api/user/list        | 获取用户列表 |
| PUT | /api/user/status/{id} | 更新用户状态 |

### 4.4 AI 相关接口

| 方法  | 路径                 | 说明                     |
| --- | ------------------ | ---------------------- |
| GET | /api/ai/manus/chat | OpenManus 智能体流式对话（SSE） |

***

## 五、配置说明

### 5.1 应用配置（application.yml）

- **服务端口**：默认 `8123`
- **应用上下文**：默认 `/api`
- **跨域配置**：允许前端访问

### 5.2 本地配置（application-local.yml）

建议在 `application-local.yml` 中配置（勿提交敏感信息）：

- **数据源**：`spring.datasource.*`（使用数据库时必填）
- **DashScope**：`spring.ai.dashscope.api-key`、`spring.ai.dashscope.chat.options.model`（如 qwen-plus）
- **搜索 API**：`search-api.api-key`（WebSearchTool 使用的百度搜索 Key）

### 5.3 MCP 配置（mcp-servers.json）

- 按需配置各 MCP 的 `command`、`args`、`env`（如 API Key）。
- 本地图搜服务示例：通过 `java -jar image-search-mcp-server.jar` 等方式启动并在 json 中配置。

***

## 六、运行与构建

### 6.1 后端运行

```bash
# 编译
mvn clean compile

# 运行（需先配置 application-local.yml）
mvn spring-boot:run

# 测试
mvn test
```

- 默认端口：`8123`，应用上下文：`/api`。

### 6.2 前端运行

```bash
# 进入前端目录
cd bishe-front

# 安装依赖
npm install

# 运行开发服务器
npm run dev

# 构建生产版本
npm run build
```

***

## 七、测试

- 后端测试类位于 `src/test/java`，覆盖核心功能和服务。
- 前端可通过开发服务器进行功能测试。
- 运行后端测试：`mvn test`。

***

## 八、依赖概览

- **后端**：
  - Spring Boot 3.4、Spring AI
  - 阿里云 DashScope SDK
  - 工具库：Jsoup、iText、Hutool、Kryo
  - API 文档：Knife4j
- **前端**：
  - Vue 3、TypeScript、Vite
  - Vue Router、Axios

***

## 九、文档与知识库

- RAG 使用的 Markdown 文档放在 `src/main/resources/document/`。
- 项目文档以此 README 为主；更细的架构与流程说明见 [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)。

***

_最后更新：根据当前代码库整理。_
