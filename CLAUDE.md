# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

「硅谷小智」——基于 LangChain4j + Spring Boot 的医院智能客服/伴诊 AI Agent（教学演示项目）。Java 17、Maven 构建（`./mvnw`）、LangChain4j `1.0.0-beta3`、Spring Boot 3.2.6。

## 常用命令

```bash
./mvnw spring-boot:run              # 启动应用（端口 8080）
./mvnw test                         # 运行全部测试
./mvnw test -Dtest=LLMTest          # 运行单个测试类
./mvnw test -Dtest=LLMTest#test1    # 运行单个测试方法
./mvnw package -DskipTests          # 打包
```

- 测试类（`src/test/` 下的 `LLMTest`、`RAGTest`、`EmbeddingTest` 等）是调用真实外部服务的演示用例，不是隔离的单元测试；运行前必须配置对应环境变量并启动依赖服务。
- 所需环境变量：`DASH_SCOPE_API_KEY`（必需）、`PINECONE_API_KEY`（向量存储）；`DEEP_SEEK_API_KEY`/`MIMO_API_KEY` 仅在切换模型配置时用到。
- 依赖的本地服务：MongoDB (`localhost:27017`)、MySQL (`localhost:3306/guiguxiaozhi`)、可选 Ollama (`localhost:11434`)。

## 架构

核心入口是 `XiaozhiAgent`（`assistant/` 包）：一个带 `@AiService(wiringMode = EXPLICIT)` 注解的接口，通过 bean 名显式装配各组件——`streamingChatModel`、`chatMemoryProvider = "chatMemoryProviderXiaozhi"`、`tools = "appointmentTools"`、`contentRetriever = "contentRetrieverXiaozhiPincone"`。所有被引用的 bean 都定义在 `config/` 包的 `@Configuration` 类中，**改装配关系时接口注解和 config bean 必须同步修改**。

`assistant/` 下的其他接口是渐进式教学示例（`Assistant` 无记忆 → `MemoryChatAssistant` 共享记忆 → `SeparateChatAssistant` 按 memoryId 隔离 → `XiaozhiAgent` 完整 Agent），保留这种递进结构。

三大能力的接线方式：

- **会话记忆**：`MessageWindowChatMemory`（maxMessages=20）+ `MongoChatMemoryStore`（`store/` 包，实现 `ChatMemoryStore`，用 `MongoTemplate` 持久化，消息经 `ChatMessageSerializer` 序列化到 MongoDB `chat_memory_db`）。`@MemoryId Long memoryId` 用于多用户会话隔离。
- **RAG**：`EmbeddingStoreConfig` 创建 `PineconeEmbeddingStore`（index `xiaozhi-index`、namespace `xiaozhi-namespace`，索引不存在时自动创建，向量维度取自 `embeddingModel.dimension()`）；Embedding 模型是 DashScope `text-embedding-v3`。知识库文档在 `src/main/resources/knowledge/*.md`，向量入库逻辑在测试类 `EmbeddingTest` 中（不在主代码里）。检索配置：maxResults=5、minScore=0.6（`XiaozhiAgentConfig#contentRetrieverXiaozhiPincone`）。
- **工具调用（Function Calling）**：`tools/` 包下 `@Tool` 注解方法。`AppointmentTools` 走 MyBatis-Plus + MySQL（`AppointmentMapper`、`mapper/AppointmentMapper.xml`）实现挂号/取消挂号/查询号源。

流式输出：`XiaozhiAgent.chat` 返回 `Flux<String>`（依赖 webflux + langchain4j-reactor），由 `XiaozhiController` 暴露 `POST /xiaozhi/chat`（produces `text/stream`）。系统提示词在 `src/main/resources/xiaozhi-prompt-template.txt`（`@SystemMessage(fromResource = ...)`，含 `{{current_date}}` 占位符）。

## LLM 接入约定

`application.properties` 中同时配置了多个模型提供方，`@AiService` 用 `EXPLICIT` 模式 + bean 名指定模型（bean 名来自各 starter 的自动配置，如 `qwenChatModel`、`qwenStreamingChatModel`）：

- OpenAI 兼容模式（当前启用）：DashScope compatible-mode + `deepseek-v4.1-flash`，也注释了 DeepSeek/Mimo 直连配置可切换
- Ollama 本地：`deepseek-r1:1.5b`
- DashScope 原生 QwenChatModel：仅限经典 qwen 系列；qwen4/deepseek 必须走 compatible-mode + OpenAiChatModel

## 其他

- API 文档：Knife4j，启动后访问 `http://localhost:8080/doc.html`。
- MySQL 连接的用户名/密码以明文写在 `application.properties`（本地开发库），修改配置时注意不要把真实密钥提交上去。
