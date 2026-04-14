# AI 视频知识库平台

## 项目简介

一个基于微服务架构的 AI 视频知识库平台，支持用户上传视频、AI 自动分析内容、生成摘要/标签/思维导图，并将内容沉淀为个人知识库。

## 技术栈

### 后端
- **框架**: Spring Boot 3.2 + Spring Cloud 2023
- **服务治理**: Nacos + Sentinel + Spring Cloud Gateway
- **消息队列**: RabbitMQ
- **缓存**: Redis + Redisson
- **数据库**: MySQL 8.0
- **搜索引擎**: Elasticsearch
- **向量数据库**: Milvus
- **AI 框架**: LangChain4j

### 前端
- **框架**: Vue 3 + Composition API
- **UI**: Element Plus
- **状态管理**: Pinia
- **HTTP**: Axios

## 微服务架构

```
┌─────────────────────────────────────────────────────────┐
│                         前端 Vue 3                       │
└─────────────────────────────┬───────────────────────────┘
                              │ HTTP/WebSocket
┌─────────────────────────────▼───────────────────────────┐
│                    API Gateway (8080)                    │
│              路由转发 / 统一认证 / 限流熔断                │
└────┬────┬────┬─────────────────────────────────────────┘
     │    │    │
┌────▼┐┌─▼──┐┌▼──────┐
│User ││Video││  AI   │
│8081 ││8082 ││ 8083  │
└─────┘└─────┘└───────┘
          │
     ┌────▼───────┐
     │ Knowledge  │
     │   8084     │
     └───────────┘
```

## 服务说明

| 服务 | 端口 | 说明 |
|------|------|------|
| gateway | 8080 | API 网关 |
| user-service | 8081 | 用户服务 |
| video-service | 8082 | 视频服务 |
| ai-service | 8083 | AI 服务 |
| knowledge-service | 8084 | 知识库服务 |

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+
- Docker & Docker Compose

### 启动基础设施

```bash
docker-compose up -d
```

### 启动微服务

```bash
# 启动各个服务
cd user-service && mvn spring-boot:run
cd video-service && mvn spring-boot:run
cd ai-service && mvn spring-boot:run
cd knowledge-service && mvn spring-boot:run
cd gateway && mvn spring-boot:run
```

## 项目结构

```
video-knowledge-base/
├── common/                 # 公共模块
│   ├── common-util/        # 工具类
│   └── common-spring-boot-starter/
├── gateway/                # API 网关
├── user-service/           # 用户服务
├── video-service/          # 视频服务
├── ai-service/             # AI 服务
├── knowledge-service/      # 知识库服务
└── docker-compose.yml     # 基础设施
```

## License

MIT
