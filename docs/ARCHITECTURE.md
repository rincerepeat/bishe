# 架构说明

## 整体流程

```
用户请求 → Controller → LoveApp / OpenManus
                ↓
        ChatClient + Advisors（记忆 / RAG / 日志）
                ↓
        大模型（DashScope）+ 可选工具 / MCP
                ↓
        同步或流式响应
```

## 智能体执行流程（OpenManus）

1. **BaseAgent.runStream**：创建 SSE，异步执行步骤循环。
2. 每步 **ReActAgent.step()**：先 **think()**，再按需 **act()**。
3. **ToolCallAgent.think()**：带 `nextStepPrompt` 调用大模型，若返回工具调用则保留 `toolCallChatResponse`，返回 true。
4. **ToolCallAgent.act()**：用 `ToolCallingManager` 执行工具，将工具结果写回 `messageList`；若调用 `terminate` 则置状态为 FINISHED。
5. 步骤结果通过 SSE 推送给前端，直到 FINISHED 或达到 maxSteps。

## RAG 检索流程（LoveApp）

1. **LoveAppDocumentLoader**：加载 `document/*.md`，按文件名解析元数据（如 status）。
2. **PgVectorVectorStoreConfig** / **LoveAppVectorStoreConfig**：将文档写入向量库（pgvector 或内存）。
3. 对话时挂载 **LoveAppRagCustomAdvisorFactory** 创建的 Advisor：按 `status` 过滤 → 向量检索 → **LoveAppContextualQueryAugmenter** 处理空上下文（非恋爱问题提示）→ 注入 Prompt 生成回答。

## 配置与扩展

- **新工具**：实现带 `@Tool` 的类，在 `ToolRegistration#allTools()` 中注册。
- **新 MCP**：在 `mcp-servers.json` 中增加一项，应用通过 `ToolCallbackProvider` 自动发现。
- **新 Agent**：继承 `BaseAgent` 或 `ReActAgent`/`ToolCallAgent`，在 Controller 中实例化并暴露接口。
