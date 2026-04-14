# AI 视频知识库平台 - 完整设计方案

## 一、项目概述

### 1.1 项目定位

**项目名称**：AI 视频知识库（Video Knowledge Base）

**一句话介绍**：用户上传视频，AI 自动理解内容，生成摘要、标签、思维导图，将视频内容结构化沉淀为个人知识库。

**核心场景**：
- 会议记录视频 → AI 生成会议摘要 & 待办事项
- 课程/培训视频 → AI 生成知识点思维导图
- 教程/科普视频 → AI 生成学习笔记 & 知识卡片
- 演讲/访谈视频 → AI 提取核心观点 & 金句

### 1.2 技术选型

| 层级 | 技术 | 说明 |
|------|------|------|
| **前端** | Vue 3 + Element Plus + Pinia | 现代化前端框架 |
| **网关** | Spring Cloud Gateway | 统一入口，路由转发 |
| **用户服务** | Spring Boot + MySQL + Redis | 用户认证、权限管理 |
| **视频服务** | Spring Boot + MySQL + MinIO | 视频上传、存储、管理 |
| **AI 服务** | Spring Boot + LangChain | AI 能力封装、Agent |
| **知识库服务** | Spring Boot + MySQL + ES | 知识库 CRUD、全文搜索 |
| **向量数据库** | Milvus / Chroma | Embedding 存储、相似度检索 |
| **消息队列** | RabbitMQ | 异步任务、解耦 |
| **注册配置** | Nacos | 服务注册、配置中心 |
| **熔断限流** | Sentinel | 流量控制、熔断降级 |
| **链路追踪** | SkyWalking | 分布式追踪 |

---

## 二、微服务架构设计

### 2.1 服务架构图

```
                                    ┌─────────────────┐
                                    │   Vue 3 前端    │
                                    │  (Web / App)   │
                                    └────────┬────────┘
                                             │
                                    ┌────────▼────────┐
                                    │  API Gateway    │
                                    │ (Spring Cloud   │
                                    │   Gateway)      │
                                    └┬──────┬───────┬─┘
                                     │      │       │
                    ┌────────────────┘      │       └────────────────┐
                    │                     │                          │
        ┌───────────▼──────────┐   ┌───────▼────────┐    ┌──────────▼──────────┐
        │     用户服务          │   │    视频服务      │    │     知识库服务        │
        │   (user-service)     │   │ (video-service) │    │ (knowledge-service) │
        │                      │   │                  │    │                      │
        │  ┌───────────────┐   │   │  ┌────────────┐  │    │  ┌────────────────┐  │
        │  │ Spring Boot   │   │   │  │Spring Boot│  │    │  │  Spring Boot   │  │
        │  │ Spring Security│   │   │  │   MinIO    │  │    │  │ Elasticsearch  │  │
        │  │ JWT           │   │   │  │  FFmpeg    │  │    │  │   MySQL       │  │
        │  └───────────────┘   │   │  └────────────┘  │    │  └────────────────┘  │
        └───────────┬──────────┘   └───────┬─────────┘    └──────────┬───────────┘
                    │                      │                          │
                    └──────────────────────┼──────────────────────────┘
                                           │
                              ┌────────────▼────────────┐
                              │      AI 服务             │
                              │   (ai-service)          │
                              │                         │
                              │  ┌──────────────────┐   │
                              │  │  LangChain       │   │
                              │  │  ├─ ASR 语音识别  │   │
                              │  │  ├─ LLM 对话     │   │
                              │  │  ├─ Embedding    │   │
                              │  │  ├─ RAG 检索     │   │
                              │  │  └─ Agent 规划    │   │
                              │  │                  │   │
                              │  │  多模态模型       │   │
                              │  │  (GPT-4V/Gemini) │   │
                              │  └──────────────────┘   │
                              │           │            │
                              └───────────┼────────────┘
                                          │
                    ┌─────────────────────┼─────────────────────┐
                    │                     │                     │
           ┌────────▼────────┐   ┌────────▼────────┐   ┌────────▼────────┐
           │    RabbitMQ     │   │   Milvus        │   │    Redis       │
           │   (消息队列)     │   │  (向量数据库)    │   │   (缓存)       │
           └─────────────────┘   └─────────────────┘   └─────────────────┘

           ┌─────────────────────────────────────────────────────────┐
           │                     Nacos                               │
           │              (注册中心 + 配置中心)                       │
           │                                                           │
           │   ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐    │
           │   │user-svc│  │video-svc│  │ ai-svc  │  │knowledge│    │
           │   └─────────┘  └─────────┘  └─────────┘  └─────────┘    │
           └─────────────────────────────────────────────────────────┘

           ┌─────────────────────────────────────────────────────────┐
           │                    Sentinel                            │
           │               (流量控制 + 熔断降级)                      │
           └─────────────────────────────────────────────────────────┘

           ┌─────────────────────────────────────────────────────────┐
           │                   SkyWalking                           │
           │                  (链路追踪)                             │
           └─────────────────────────────────────────────────────────┘
```

### 2.2 服务职责划分

| 服务 | 端口 | 职责 | 核心技术 |
|------|------|------|---------|
| **gateway** | 8080 | 路由、认证、限流 | Spring Cloud Gateway |
| **user-service** | 8081 | 用户注册登录、权限 | Spring Security + JWT + Redis |
| **video-service** | 8082 | 视频上传、转码、播放 | MinIO、FFmpeg |
| **ai-service** | 8083 | AI 分析、LLM 调用、Agent | LangChain、多模态模型 |
| **knowledge-service** | 8084 | 知识库、思维导图、全文搜索 | MySQL + Elasticsearch |

### 2.3 服务间通信

| 调用方式 | 场景 |
|---------|------|
| **HTTP/REST** | 同步调用，如知识库查询 |
| **Feign** | 服务间声明式调用 |
| **RabbitMQ** | 异步任务，如 AI 分析任务 |
| **WebSocket** | 实时推送，如分析进度 |

### 2.4 API 路由设计

```
/api/v1
├── /auth
│   ├── POST   /register          # 注册
│   └── POST   /login             # 登录
│
├── /user
│   ├── GET    /info              # 用户信息
│   └── PUT    /info              # 更新用户信息
│
├── /video
│   ├── GET    /list              # 视频列表
│   ├── POST   /upload            # 上传视频
│   ├── DELETE /{id}              # 删除视频
│   ├── GET    /{id}              # 视频详情
│   └── GET    /{id}/analysis     # AI 分析结果
│
├── /ai
│   ├── POST   /analyze/{videoId} # 触发 AI 分析
│   ├── POST   /chat              # AI 问答
│   ├── GET    /progress/{taskId} # 分析进度
│   └── POST   /mindmap/{videoId} # 生成思维导图
│
└── /knowledge
    ├── GET    /list              # 知识库列表
    ├── POST   /create            # 创建知识库
    ├── GET    /{id}/items        # 知识库内容
    ├── POST   /{id}/add          # 添加知识条目
    └── GET    /search            # 全文搜索
```

---

## 三、核心功能模块

### 3.1 用户服务 (user-service)

```
功能清单：
├── 用户注册（邮箱/手机）
├── 用户登录（JWT Token）
├── Token 刷新
├── 个人信息管理
├── 兴趣标签设置
└── 分布式 Session 管理（Redis）

安全机制：
├── 密码加密（BCrypt）
├── JWT 双 Token（Access + Refresh）
├── 接口权限校验
└── 敏感操作验证码
```

### 3.2 视频服务 (video-service)

```
功能清单：
├── 视频上传（分片上传、断点续传）
├── 视频转码（FFmpeg 提取音频）
├── 视频播放（流媒体支持）
├── 视频列表（分页、筛选）
├── 封面提取
└── 视频删除

文件处理：
├── MinIO 对象存储（兼容 S3）
├── 本地缓存加速
├── CDN 加速（可选）
└── 存储容量管理
```

### 3.3 AI 服务 (ai-service)

```
功能清单：
├── ASR 语音识别（音频 → 文本）
├── 文本摘要生成
├── 智能标签生成
├── 关键词提取
├── 章节自动划分
├── 思维导图生成
├── AI 知识问答（RAG）
├── 多模态理解（视频帧 + 音频）
└── AI Agent 任务规划

高级功能：
├── 多 Agent 协作
├── 任务链执行（Chain）
├── 向量 Embedding 生成
└── 相似内容检索
```

### 3.4 知识库服务 (knowledge-service)

```
功能清单：
├── 知识库创建/编辑/删除
├── 知识条目管理
├── 思维导图编辑/导出
├── 知识卡片生成
├── 全文检索（Elasticsearch）
├── 知识图谱可视化
└── 数据导出（Markdown/PDF）

搜索能力：
├── 关键词搜索
├── 语义搜索（Embedding）
├── 知识关联推荐
└── 高亮显示
```

---

## 四、AI 知识体系详解

### 4.1 必须掌握的基础 AI 知识

#### 4.1.1 ASR 语音识别

```
原理：
  音频 → 预处理（降噪、分段） → 声学模型 → 语音特征 → 解码 → 文本

技术方案：
├── 阿里云 ASR
│   ├── 支持中文 99%+ 准确率
│   ├── 支持时间戳
│   └── API 调用简单
│
├── 讯飞 ASR
│   ├── 垂直领域优化（教育/医疗）
│   ├── 方言识别
│   └── 实时语音转写
│
└── Whisper (OpenAI)
    ├── 开源可本地部署
    ├── 支持 99 种语言
    └── 英文识别最强

项目集成：
  1. FFmpeg 提取视频音频 → PCM/WAV
  2. 调用 ASR API 识别
  3. 获取带时间戳的文本
  4. 存储识别结果
```

#### 4.1.2 自然语言处理基础

```
【文本预处理】
├── 分词（Jieba / HanLP）
├── 去停用词
├── 词性标注
└── 命名实体识别（NER）

【关键词提取】
├── TF-IDF
│   ├── 词频（TF）
│   └── 逆文档频率（IDF）
└── TextRank
    └── PageRank 思想应用于词

【文本摘要】
├── 抽取式
│   └── 从原文抽取重要句子
└── 生成式
    └── LLM 理解后重新生成

【Embedding 向量化】
├── 将文本转为稠密向量
├── 语义相似度计算
├── 余弦相似度 / 点积
└── 用于 RAG 检索
```

#### 4.1.3 Prompt Engineering

```
【基础概念】
├── System Prompt：定义 AI 角色和行为
├── User Prompt：用户输入
├── Few-shot：提供示例让 AI 学习
└── Zero-shot：直接给出任务

【高级技巧】
├── Chain-of-Thought (CoT)
│   └── 引导 AI 逐步推理
│
├── Few-shot Chain-of-Thought
│   └── 示例 + 推理过程
│
├── Tree of Thoughts (ToT)
│   └── 多路径探索推理
│
└── Prompt 模板化
    └── 变量替换、复用

【实战模板】
┌─────────────────────────────────────────┐
│ System:                                 │
│ 你是一个专业的视频内容分析助手。          │
│ 请根据用户提供的视频文本内容，            │
│ 生成简洁、准确的内容摘要。               │
├─────────────────────────────────────────┤
│ User:                                   │
│ 视频标题：{title}                        │
│ 识别文本：{transcript}                   │
│                                        │
│ 请生成：                                 │
│ 1. 一段 100 字以内的摘要                 │
│ 2. 5 个关键词                           │
│ 3. 3 个主要章节                         │
└─────────────────────────────────────────┘
```

#### 4.1.4 LLM API 调用

```
【OpenAI GPT 系列】
├── GPT-4
│   ├── 强大的推理能力
│   ├── 支持 Function Calling
│   └── JSON Mode 结构化输出
│
└── GPT-4V（多模态）
    ├── 支持图像理解
    └── 支持视频帧分析

【国内大模型】
├── 阿里通义千问
│   ├── qwen-turbo / plus / max
│   └── 中文优化
│
├── 百度文心一言
│   ├── ERNIE-4.0
│   └── 中文理解强
│
└── 智谱 GLM
    ├── ChatGLM-4
    └── 开源可本地部署

【API 调用示例（Spring Boot）】
```java
@Configuration
public class OpenAIClient {
    @Value("${ai.api.key}")
    private String apiKey;

    public String chat(String prompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> body = Map.of(
            "model", "gpt-4",
            "messages", List.of(
                Map.of("role", "user", "content", prompt)
            ),
            "temperature", 0.7
        );

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(
            "https://api.openai.com/v1/chat/completions",
            entity, Map.class
        );

        return (String) ((Map) ((List) response.getBody().get("choices")).get(0))
            .get("message");
    }
}
```
```

#### 4.1.5 RAG（检索增强生成）

```
【为什么需要 RAG】
├── LLM 知识有截止日期
├── 私域数据 LLM 不知道
├── 幻觉问题（胡说八道）
└── RAG = 检索 + 生成

【RAG 流程】
```
用户问题
    │
    ▼
Embedding 模型 → 将问题转为向量
    │
    ▼
向量数据库检索 → 找到最相关的知识片段
    │
    ▼
将检索结果注入 Prompt
    │
    ▼
LLM 基于上下文生成回答
```

【向量数据库选型】
├── Milvus（企业级）
│   ├── 支持十亿级向量
│   ├── 高性能 ANN 检索
│   └── 分布式架构
│
├── Chroma（轻量级）
│   ├── 部署简单
│   ├── Python 优先
│   └── 开发测试用
│
└── Pinecone（云服务）
    ├── 全托管
    └── 按量付费

【Embedding 模型】
├── OpenAI text-embedding-3
│   ├── 1536 维向量
│   └── API 调用
│
├── 阿里 M3E
│   ├── 中文优化
│   └── 开源可部署
│
└── 智谱 Embedding
    └── 中文优化
```

---

### 4.2 进阶 AI 知识

#### 4.2.1 LangChain 开发框架

```
【LangChain 核心概念】

1. Model I/O - 模型交互
   ├── LLMs（大语言模型）
   ├── Chat Models（对话模型）
   ├── Prompt Templates
   └── Output Parsers

2. Retrieval - 检索
   ├── Document Loaders
   ├── Text Splitters
   ├── Embeddings
   └── Vector Stores

3. Chains - 链
   ├── LLMChain
   ├── RetrievalQAChain
   └── Custom Chains

4. Agents - 智能体
   ├── Agent
   ├── Tool
   └── Toolkit

【项目中的使用场景】

场景1：AI 分析链
```java
// 定义分析链
Chain summarizeChain = new SummarizeChain(llm);
Chain tagChain = new TagGenerationChain(llm);
Chain mindmapChain = new MindmapChain(llm);

// 组合执行
String transcript = asrService.recognize(videoPath);
String summary = summarizeChain.run(transcript);
List<String> tags = tagChain.run(transcript);
JSONObject mindmap = mindmapChain.run(transcript);
```

场景2：RAG 问答
```java
// 加载文档
DocumentLoader loader = new PDFLoader(filePath);
List<Document> docs = loader.load();

// 分割文本
TextSplitter splitter = new RecursiveCharacterTextSplitter(1000, 200);
List<Document> chunks = splitter.splitDocuments(docs);

// 存储向量
Milvus vectorStore = new Milvus(embeddings);
vectorStore.addDocuments(chunks);

// RAG 问答
RetrievalQAChain qaChain = RetrievalQAChain.fromLLM(llm, vectorStore);
String answer = qaChain.run("视频的主要内容是什么？");
```

场景3：Agent 任务规划
```java
// 定义工具
Tool asrTool = new Tool("ASR", audioToText);
Tool summarizeTool = new Tool("Summarize", summarize);
Tool tagTool = new Tool("Tag", generateTags);

// 创建 Agent
Agent agent = new Agent(llm, [asrTool, summarizeTool, tagTool]);

// 执行任务
AgentExecutor executor = new AgentExecutor(agent);
executor.run("分析这个视频，生成摘要和标签");
```
```

#### 4.2.2 AI Agent（智能体）

```
【什么是 Agent】

Agent = LLM + Planning + Memory + Tools

┌─────────────────────────────────────┐
│            Agent                    │
│  ┌─────────────────────────────┐   │
│  │         LLM (大脑)           │   │
│  └─────────────────────────────┘   │
│  ┌─────────────────────────────┐   │
│  │      Planning (规划)         │   │
│  │   ├─ 任务拆解                │   │
│  │   └─ 执行顺序                │   │
│  └─────────────────────────────┘   │
│  ┌─────────────────────────────┐   │
│  │      Memory (记忆)           │   │
│  │   ├─ 短期记忆                │   │
│  │   └─ 长期记忆                │   │
│  └─────────────────────────────┘   │
│  ┌─────────────────────────────┐   │
│  │       Tools (工具)           │   │
│  │   ├─ ASR 语音识别            │   │
│  │   ├─ 搜索工具                │   │
│  │   └─ 计算工具                │   │
│  └─────────────────────────────┘   │
└─────────────────────────────────────┘

【ReAct 模式】

Reasoning + Acting = ReAct

用户上传视频
    │
    ▼
Thought: 我需要先提取音频，然后用 ASR 转成文字
    │
    ▼
Action: call_asr(video_path)
    │
    ▼
Observation: 获取到文本，共 5000 字
    │
    ▼
Thought: 文本获取成功，现在生成摘要
    │
    ▼
Action: call_summarize(text)
    │
    ▼
Observation: 摘要生成完成
    │
    ▼
Thought: 继续生成标签和思维导图
    │
    ▼
Action: call_tags(text) + call_mindmap(text)
    │
    ▼
Final Answer: 整合所有结果，返回用户

【项目中的 Agent 设计】

┌─────────────────────────────────────────────────────┐
│                 VideoAnalysisAgent                   │
│                                                      │
│  目标：完成视频的完整 AI 分析                          │
│                                                      │
│  工具：                                              │
│  ├── extract_audio()     - 提取音频                  │
│  ├── asr_recognize()     - 语音识别                  │
│  ├── summarize_text()    - 生成摘要                  │
│  ├── extract_keywords()  - 提取关键词                │
│  ├── generate_tags()     - 生成标签                  │
│  ├── split_chapters()    - 章节划分                  │
│  ├── generate_mindmap()  - 生成思维导图              │
│  └── save_to_knowledge() - 存入知识库                 │
│                                                      │
│  执行流程：                                          │
│  1. extract_audio → asr_recognize                  │
│  2. 并行: summarize + keywords + tags + chapters      │
│  3. generate_mindmap (依赖摘要)                     │
│  4. save_to_knowledge                               │
└─────────────────────────────────────────────────────┘
```

#### 4.2.3 多模态模型

```
【什么是多模态】

单一模型处理多种数据：
├── 文本 (Text)
├── 图像 (Image)
├── 音频 (Audio)
├── 视频 (Video)
└── 文档 (Document)

【主流多模态模型】

1. GPT-4V (OpenAI)
   ├── 支持图像输入
   ├── 视频帧序列分析
   ├── 强推理能力
   └── API: vision API

2. Gemini 1.5 (Google)
   ├── 原生多模态
   ├── 100 万 token 上下文
   ├── 视频直接输入
   └── API: Gemini API

3. 阿里云 VOD AI
   ├── 视频分类
   ├── 标签生成
   ├── 封面提取
   └── 面向企业

【项目中的多模态应用】

场景1：视频封面自动生成
```
视频输入
    │
    ▼
每隔 5 秒取一帧
    │
    ▼
GPT-4V 分析各帧
    │
    ▼
选择最佳帧作为封面
    │
    ▼
AI 生成封面描述
```

场景2：视频内容理解
```
视频输入
    │
    ▼
抽取关键帧（场景切换时）
    │
    ▼
多模态模型分析
├── 理解画面内容
├── 理解文字/字幕
├── 结合音频理解
    │
    ▼
综合输出内容理解结果
```

场景3：图文音视频融合理解
```
一份课程视频：
├── 视频画面（PPT + 讲解）
├── 音频（老师讲解）
└── 字幕（识别文本）

多模态理解：
├── 画面识别：PPT 内容、老师动作
├── 音频识别：讲解内容、口音
├── 语义融合：画面 + 讲解 = 完整知识
    │
    ▼
输出：
├── 知识点提取
├── 章节划分
└── 学习建议
```
```

#### 4.2.4 向量数据库深度应用

```
【Embedding 生成流程】
原始文本 → 清洗 → 分块 → Embedding Model → 向量

【分块策略 (Chunking)】
├── 固定大小分块
│   └── 500 / 1000 / 2000 tokens
│
├── 语义分块
│   └── 按段落/句子分割
│
└── 滑动窗口
    └── overlap 保持上下文

【向量索引类型】
├── FLAT
│   └── 精确检索，暴力计算
│
├── IVF (Inverted File)
│   ├── 聚类加速
│   └── 近似检索
│
├── HNSW (Hierarchical NSW)
│   ├── 图索引
│   ├── 高性能
│   └── 常用选择
│
└── PQ (Product Quantization)
    ├── 压缩向量
    └── 节省内存

【相似度度量】
├── 余弦相似度 (Cosine)
│   └── 夹角，越大越相似
│
├── 点积 (Dot Product)
│   └── 向量相乘求和
│
└── 欧氏距离 (L2)
    └── 几何距离，越小越相似

【项目应用场景】
场景1：视频内容检索
```
用户搜索："关于 Python 入门"
    │
    ▼
Embedding("关于 Python 入门")
    │
    ▼
Milvus 相似度检索
    │
    ▼
返回最相关的视频片段
```

场景2：知识库问答
```
用户问题："如何学习机器学习？"
    │
    ▼
Embedding(问题)
    │
    ▼
检索 Top-K 相关知识片段
    │
    ▼
注入 Prompt
    │
    ▼
LLM 生成回答
```

场景3：内容去重/相似检测
```
上传新视频
    │
    ▼
生成视频摘要 Embedding
    │
    ▼
与已有视频 Embedding 比对
    │
    ▼
相似度 > 0.9 → 提示重复
```
```

---

## 五、中间件详解

### 5.1 Nacos（注册中心 + 配置中心）

```
【为什么需要 Nacos】
├── 服务发现：微服务间相互感知
├── 配置管理：统一配置、热更新
└── 避免硬编码

【核心概念】
├── Namespace：隔离不同环境（dev/test/prod）
├── Group：服务分组
├── DataID：配置文件标识
└── Service：注册的服务实例

【服务注册流程】
service启动
    │
    ▼
读取 Nacos 配置（地址、端口）
    │
    ▼
向 Nacos Server 注册服务
    │
    ▼
心跳保活（每 5 秒）
    │
    ▼
服务下线 → Nacos 自动剔除

【配置中心流程】
Nacos 配置变更
    │
    ▼
推送给所有订阅的客户端
    │
    ▼
Spring Cloud 自动刷新 @Value / @RefreshScope
```

### 5.2 Sentinel（熔断限流）

```
【为什么需要 Sentinel】
├── 保护系统不被流量冲垮
├── 防止雪崩效应
├── 提高系统可用性
└── 流量控制

【核心概念】
├── 资源：被保护的业务方法
├── 规则：限流/熔断/降级规则
└── 账单：请求通过/拒绝/异常统计

【三大功能】

1. 流量控制 (Flow Control)
   ├── QPS 控制
   ├── 并发控制
   ├── 预热/冷启动
   └── 匀速排队
   │
   举例：AI 分析接口 QPS=10
   请求 > 10 → 拒绝/排队

2. 熔断降级 (Circuit Breaker)
   ├── 慢调用比例
   ├── 异常比例
   └── 异常数
   │
   举例：AI 服务响应慢/报错
   触发熔断 → 快速失败 → 恢复探测

3. 系统自适应 (Adaptive)
   ├── CPU 使用率
   ├── 入口 QPS
   └── 响应时间

【项目应用场景】
├── 视频上传：QPS 限流
├── AI 分析：并发数限制
├── 知识库搜索：滑动窗口限流
└── 公共接口：熔断降级
```

### 5.3 SkyWalking（链路追踪）

```
【为什么需要链路追踪】
├── 快速定位问题
├── 分析性能瓶颈
├── 了解系统依赖
└── 分布式追踪

【核心概念】
├── Trace：一次请求的完整链路
├── Span：链路中的每个操作
├── Segment：同一进程内的 Span 集合
└── Tag/Log：附加信息

【链路示例】
用户请求 /api/video/upload
    │
    ├─[Span] Gateway: 5ms
    │
    ├─[Span] Video Service: 100ms
    │   ├─[Span] MinIO Upload: 80ms
    │   └─[Span] DB Insert: 15ms
    │
    ├─[Span] RabbitMQ: 10ms
    │
    ├─[Span] AI Service: 2000ms (异步)
    │   ├─[Span] ASR: 1500ms
    │   └─[Span] LLM: 400ms
    │
    └─[Span] WebSocket Push: 5ms

【项目应用场景】
├── 监控各服务响应时间
├── 分析 AI 分析耗时
├── 定位视频上传瓶颈
└── 追踪用户行为
```

### 5.4 RabbitMQ（消息队列）

```
【为什么需要消息队列】
├── 异步处理：耗时任务解耦
├── 流量削峰：高峰期缓冲
├── 服务解耦：生产者消费者分离
└── 可靠传输：消息确认机制

【核心概念】
├── Producer：生产者
├── Consumer：消费者
├── Queue：队列（存放消息）
├── Exchange：交换机（路由消息）
├── Binding：绑定（队列与交换机）
└── Message：消息体

【Exchange 类型】
├── Direct：精确匹配 routing key
├── Fanout：广播到所有绑定队列
├── Topic：通配符匹配
└── Headers：按 header 属性匹配

【消息可靠性】
├── 确认模式 (ACK)
│   ├── 自动 ACK
│   └── 手动 ACK（必须确认）
│
├── 持久化
│   ├── 消息持久化
│   ├── 队列持久化
│   └── 磁盘存储
│
└── 死信队列 (DLX)
    └── 失败消息处理

【项目应用场景】
场景1：视频上传完成，触发 AI 分析
```
Video Service
    │
    │ 发送消息
    │ {videoId, userId, videoPath}
    │
    ▼
exchange: ai.exchange
routingKey: ai.analyze
    │
    ▼
queue: ai.analyze.queue
    │
    ▼
AI Service 消费
    │
    ▼
执行 ASR → LLM 分析
    │
    ▼
结果存入 DB
    │
    ▼
WebSocket 推送前端
```

场景2：任务链执行
```
Step 1: ASR 识别完成
    │
    ▼ 发布消息
Step 2: 摘要生成消费
    │
    ▼ 发布消息
Step 3: 标签生成消费
    │
    ▼ 发布消息
Step 4: 思维导图生成消费
    │
    ▼
通知用户分析完成
```

【Spring AMQP 配置】
```yaml
spring:
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
    listener:
      simple:
        acknowledge-mode: manual
        prefetch: 10
    template:
      mandatory: true
```
```

### 5.5 Redis（缓存）

```
【Redis 数据结构】
├── String：简单键值
├── Hash：对象存储
├── List：列表/队列
├── Set：无序集合（去重）
├── ZSet：有序集合（排序）
├── Geo：地理位置
└── Bitmap：位图（状态）

【项目应用场景】

场景1：Session 分布式管理
```
用户登录
    │
    ▼
生成 Session 存入 Redis
key: session:{userId}
value: {token, userInfo, expire}
    │
    ▼
其他服务从 Redis 获取 Session
```

场景2：AI 分析结果缓存
```
首次分析视频
    │
    ▼
结果存入 Redis
key: analysis:{videoId}
value: {summary, tags, ...}
ttl: 7 days
    │
    ▼
再次查询直接返回缓存
```

场景3：分布式锁
```
视频分析任务
    │
    ▼
获取锁
SET lock:video:{videoId} {uniqueId} NX EX 300
    │
    ▼ 获取成功
执行分析
    │
    ▼
释放锁
    │
    ▼ 获取失败
跳过/等待重试
```

场景4：实时进度
```
AI 分析进度
    │
    ▼
存入 Redis
key: progress:{taskId}
value: {step: "asr", percent: 50}
    │
    ▼
WebSocket 推送前端
```

场景5：热门视频排行
```
ZINCRBY video:views {videoId} 1
    │
    ▼
ZREVRANGE video:views 0 9
    │
    ▼
获取 Top 10 热门视频
```

【Redis 集群方案】
├── Redis Sentinel：主从 + 自动切换
├── Redis Cluster：分片集群
└── 主从复制：读写分离
```

### 5.6 Elasticsearch（全文搜索）

```
【为什么需要 ES】
├── 海量数据全文检索
├── 分词搜索
├── 高亮显示
├── 聚合分析
└── 实时搜索

【核心概念】
├── Index：相当于数据库
├── Document：相当于记录
├── Field：字段
├── Mapping：结构定义
└── Shard：分片（数据分片）

【倒排索引原理】
正排：ID → 文档内容
倒排：词 → 文档 ID 列表

搜索 "Java 教程"
    │
    ▼
分词：["Java", "教程"]
    │
    ▼
倒排索引查找
Java → [doc1, doc3, doc5]
教程 → [doc1, doc4, doc5]
    │
    ▼
合并结果：doc1, doc5 同时包含
    │
    ▼
返回匹配文档

【项目应用场景】
场景1：知识库全文搜索
```
用户搜索："机器学习入门"
    │
    ▼
ES 分词："机器学习" "入门"
    │
    ▼
查询索引 knowledge_items
    │
    ▼
返回匹配结果 + 高亮
```

场景2：视频内容搜索
```
用户搜索："如何学习 Python"
    │
    ▼
同时搜索：
├── 视频标题
├── AI 摘要
├── 标签
└── 知识卡片
    │
    ▼
返回相关视频列表
```

【ES + AI 融合】
├── 关键词搜索：ES 倒排
├── 语义搜索：Embedding 相似度
└── 混合搜索：BM25 + 向量融合
```

---

## 六、数据库设计

### 6.1 各服务数据库划分

```
┌─────────────────────────────────────────────────────────┐
│                      MySQL 8.0                          │
│                                                         │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐    │
│  │ user_db     │  │  video_db   │  │knowledge_db │    │
│  │             │  │             │  │             │    │
│  │ - user      │  │ - video     │  │ - kb        │    │
│  │ - role      │  │ - analysis  │  │ - kb_item   │    │
│  │ - permission│  │ - tag       │  │ - mindmap   │    │
│  └─────────────┘  └─────────────┘  └─────────────┘    │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│                   Milvus (向量数据库)                    │
│                                                         │
│  ┌──────────────────┐  ┌──────────────────┐           │
│  │ video_embedding  │  │ knowledge_emb    │           │
│  │                  │  │                  │           │
│  │ 视频摘要向量      │  │ 知识条目向量      │           │
│  │ 视频内容向量      │  │ 文本块向量        │           │
│  └──────────────────┘  └──────────────────┘           │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│                  Elasticsearch                           │
│                                                         │
│  ┌──────────────────┐  ┌──────────────────┐           │
│  │ video_index      │  │ knowledge_index  │           │
│  │                  │  │                  │           │
│  │ 视频标题/摘要/标签│  │ 知识库全文索引    │           │
│  │ 全文检索         │  │ 思维导图内容      │           │
│  └──────────────────┘  └──────────────────┘           │
└─────────────────────────────────────────────────────────┘
```

### 6.2 核心表结构

#### 用户服务数据库 (user_db)

```sql
-- 用户表
CREATE TABLE `user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL,
    `email` VARCHAR(100),
    `phone` VARCHAR(20),
    `avatar_url` VARCHAR(500),
    `status` TINYINT DEFAULT 1 COMMENT '1-正常 0-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 角色表
CREATE TABLE `role` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `code` VARCHAR(50) NOT NULL UNIQUE,
    `name` VARCHAR(100),
    `description` VARCHAR(255)
);

-- 用户角色关联表
CREATE TABLE `user_role` (
    `user_id` BIGINT NOT NULL,
    `role_id` BIGINT NOT NULL,
    PRIMARY KEY (`user_id`, `role_id`)
);

-- 权限表
CREATE TABLE `permission` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `code` VARCHAR(100) NOT NULL UNIQUE,
    `name` VARCHAR(100),
    `parent_id` BIGINT DEFAULT 0,
    `type` TINYINT COMMENT '1-菜单 2-按钮'
);
```

#### 视频服务数据库 (video_db)

```sql
-- 视频表
CREATE TABLE `video` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `title` VARCHAR(255) NOT NULL,
    `description` TEXT,
    `cover_url` VARCHAR(500),
    `video_url` VARCHAR(500) NOT NULL,
    `duration` INT COMMENT '时长秒',
    `file_size` BIGINT COMMENT '字节',
    `file_path` VARCHAR(500),
    `status` TINYINT DEFAULT 0 COMMENT '0-待处理 1-分析中 2-成功 3-失败',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_status` (`status`)
);

-- 视频标签表
CREATE TABLE `video_tag` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `video_id` BIGINT NOT NULL,
    `tag` VARCHAR(50) NOT NULL,
    `weight` DECIMAL(3,2) COMMENT '权重',
    FOREIGN KEY (`video_id`) REFERENCES `video`(`id`)
);

-- AI 分析结果表
CREATE TABLE `video_analysis` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `video_id` BIGINT NOT NULL UNIQUE,
    `transcript` TEXT COMMENT '语音识别文本',
    `ai_summary` TEXT COMMENT 'AI 摘要',
    `ai_keywords` JSON COMMENT '关键词数组',
    `ai_tags` JSON COMMENT '标签数组',
    `ai_chapters` JSON COMMENT '章节划分',
    `mindmap_data` JSON COMMENT '思维导图 JSON',
    `embedding_vector` JSON COMMENT '向量存储引用',
    `analysis_status` TINYINT DEFAULT 0,
    `analysis_time` DATETIME,
    `error_message` VARCHAR(500),
    FOREIGN KEY (`video_id`) REFERENCES `video`(`id`)
);
```

#### 知识库服务数据库 (knowledge_db)

```sql
-- 知识库表
CREATE TABLE `knowledge_base` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `name` VARCHAR(100) NOT NULL,
    `description` TEXT,
    `parent_id` BIGINT DEFAULT 0 COMMENT '0-根目录',
    `icon` VARCHAR(50),
    `color` VARCHAR(20),
    `item_count` INT DEFAULT 0,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`)
);

-- 知识条目表
CREATE TABLE `knowledge_item` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `kb_id` BIGINT NOT NULL,
    `video_id` BIGINT COMMENT '关联视频',
    `title` VARCHAR(255) NOT NULL,
    `content` TEXT,
    `item_type` TINYINT COMMENT '1-视频摘要 2-手动笔记 3-思维导图 4-标签集合',
    `source` VARCHAR(50) COMMENT '来源：video/manual/ai',
    `metadata` JSON COMMENT '附加信息',
    `embedding_vector` VARCHAR(500) COMMENT '向量 ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_kb_id` (`kb_id`),
    INDEX `idx_video_id` (`video_id`)
);

-- 思维导图表
CREATE TABLE `mindmap` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `item_id` BIGINT NOT NULL,
    `video_id` BIGINT,
    `title` VARCHAR(255),
    `data` JSON NOT NULL COMMENT '思维导图 JSON 数据',
    `style` JSON COMMENT '样式配置',
    `version` INT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`item_id`) REFERENCES `knowledge_item`(`id`)
);
```

---

## 七、项目结构

### 7.1 整体目录结构

```
video-knowledge-base/
│
├── /前端 (video-knowledge-web)
│   ├── /src
│   │   ├── /api           # API 接口封装
│   │   ├── /assets        # 静态资源
│   │   ├── /components    # 公共组件
│   │   ├── /composables   # 组合式函数
│   │   ├── /layouts       # 布局组件
│   │   ├── /router        # 路由配置
│   │   ├── /stores        # Pinia 状态管理
│   │   ├── /utils         # 工具函数
│   │   ├── /views         # 页面视图
│   │   ├── App.vue
│   │   └── main.ts
│   ├── package.json
│   └── vite.config.ts
│
├── /后端微服务
│   ├── /gateway           # API 网关 (8080)
│   ├── /user-service      # 用户服务 (8081)
│   ├── /video-service     # 视频服务 (8082)
│   ├── /ai-service        # AI 服务 (8083)
│   ├── /knowledge-service # 知识库服务 (8084)
│   └── /common            # 公共模块
│       ├── /common-util   # 工具类
│       ├── /common-spring-boot-starter
│       └── /rpc-interface # Feign 接口定义
│
├── /基础设施
│   ├── /nacos             # Nacos 配置
│   ├── /sentinel          # Sentinel 规则
│   └── /skywalking         # 链路追踪配置
│
├── docker-compose.yml      # 基础设施容器化
├── pom.xml                 # 父 POM
└── README.md
```

### 7.2 各微服务结构

```
video-service/
├── src/main/java/com/vkb/video/
│   ├── VideoApplication.java
│   ├── /config
│   │   ├── MinioConfig.java
│   │   ├── RabbitMQConfig.java
│   │   └── WebSocketConfig.java
│   ├── /controller
│   │   ├── VideoController.java
│   │   └── VideoAnalysisController.java
│   ├── /service
│   │   ├── VideoService.java
│   │   ├── VideoUploadService.java
│   │   └── VideoAnalysisService.java
│   ├── /repository
│   │   ├── VideoMapper.java
│   │   └── VideoAnalysisMapper.java
│   ├── /entity
│   │   ├── Video.java
│   │   └── VideoAnalysis.java
│   ├── /dto
│   │   ├── VideoUploadDTO.java
│   │   └── VideoAnalysisDTO.java
│   ├── /mq
│   │   ├── VideoMessageProducer.java
│   │   └── VideoMessageConsumer.java
│   └── /websocket
│       └── AnalysisProgressWebSocket.java
└── src/main/resources/
    ├── application.yml
    ├── mapper/
    └── bootstrap.yml
```

---

## 八、开发阶段规划

### 第一阶段：基础设施搭建（2 周）

| 任务 | 技术 | 产出 |
|------|------|------|
| Nacos 部署 | Docker | 运行中的注册中心 |
| MySQL 部署 | Docker | 数据库实例 |
| Redis 部署 | Docker | 缓存服务 |
| RabbitMQ 部署 | Docker | 消息队列 |
| 项目脚手架 | Spring Cloud | 5 个微服务项目 |
| 统一配置 | Nacos | 各服务配置中心 |

### 第二阶段：核心功能实现（4 周）

| 任务 | 服务 | 产出 |
|------|------|------|
| 用户注册登录 | user-service | JWT 认证 |
| 视频上传 | video-service | 分片上传 |
| 视频列表/播放 | video-service | 基础 CRUD |
| AI 分析链路 | ai-service | ASR + LLM |
| 知识库管理 | knowledge-service | CRUD |

### 第三阶段：高级功能（3 周）

| 任务 | 技术 | 产出 |
|------|------|------|
| RAG 问答 | Milvus + LangChain | AI 问答 |
| 思维导图 | ECharts | 可视化编辑 |
| 全文搜索 | Elasticsearch | 知识库搜索 |
| 多 Agent | LangChain Agent | 任务规划 |
| 导出功能 | 多种格式 | 图片/PDF/MD |

### 第四阶段：工程化完善（2 周）

| 任务 | 技术 | 产出 |
|------|------|------|
| Sentinel 限流 | 规则配置 | 流量保护 |
| SkyWalking 链路 | 配置接入 | 全链路追踪 |
| Docker 部署 | docker-compose | 一键部署 |
| 性能优化 | 缓存/索引 | 性能提升 |

---

## 九、求职亮点总结

### 9.1 技术深度

| 亮点 | 说明 |
|------|------|
| **微服务架构** | 完整微服务设计，服务拆分、治理 |
| **消息队列** | RabbitMQ 异步任务，解耦设计 |
| **缓存策略** | Redis 多场景应用（Session/锁/缓存/计数） |
| **全文搜索** | Elasticsearch 知识库检索 |
| **向量数据库** | Milvus RAG 应用 |
| **LLM 应用** | Prompt Engineering、RAG、Function Calling |
| **LangChain** | Agent、Chain、工具封装 |
| **AI Agent** | ReAct 模式、任务规划 |
| **多模态** | GPT-4V/Gemini 视频理解 |
| **工程能力** | Nacos/Sentinel/SkyWalking |

### 9.2 项目差异化

1. **AI 落地**：不是 Demo，是完整的 AI 工程化应用
2. **知识管理**：切合"视频学习"真实场景
3. **技术全面**：覆盖 Java 后端 + 前端 + AI + 基础设施
4. **可扩展性**：微服务架构，便于扩展新功能

### 9.3 面试高频问题准备

1. **为什么选择微服务？** → 独立部署、职责分离、技术异构
2. **服务间如何通信？** → HTTP/Feign + RabbitMQ
3. **消息队列如何保证可靠性？** → 手动 ACK + 持久化 + 死信队列
4. **RAG 是什么？如何实现？** → 向量检索 + LLM 生成
5. **LangChain 核心概念？** → Model/Chain/Agent/Tool
6. **Agent 如何规划任务？** → ReAct 模式、Thought-Action-Observation
7. **多模态模型了解吗？** → GPT-4V/Gemini 视频理解
8. **Sentinel 熔断原理？** → 慢调用比例、异常比例

---

## 十、学习路线建议

### AI 知识学习路径

```
第一周：AI 基础
├── 语音识别原理 (ASR)
├── 文本 Embedding 概念
├── Prompt Engineering 基础
└── OpenAI API 调用

第二周：LLM 应用
├── RAG 原理与实现
├── 向量数据库 (Milvus/Chroma)
├── LangChain 核心概念
└── 项目集成 RAG

第三周：进阶 AI
├── LangChain Agent
├── ReAct 模式
├── 多模态模型原理
└── Function Calling

第四周：项目实战
├── 完成 AI 服务开发
├── 集成到知识库
├── 测试与优化
└── 面试准备
```

### 中间件学习路径

```
第一周：Redis + RabbitMQ
├── Redis 数据结构
├── Redis 分布式锁
├── RabbitMQ 核心概念
└── Spring AMQP 集成

第二周：Nacos + Sentinel
├── Nacos 注册中心
├── Nacos 配置中心
├── Sentinel 限流规则
└── 熔断降级配置

第三周：ES + 链路追踪
├── Elasticsearch 索引
├── ES 查询 DSL
├── SkyWalking 接入
└── 日志聚合

第四周：项目集成
├── 各中间件整合
├── 性能测试
├── 问题排查
└── 优化总结
```
