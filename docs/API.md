# 模型服务体验平台 API 接口文档

## 概述

本文档描述了模型服务体验平台的REST API接口规范。

- **基础URL**: `http://localhost:8080/api`
- **数据格式**: JSON
- **编码**: UTF-8

## 通用响应格式

所有API响应遵循统一的格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": "2024-01-20T10:30:00"
}
```

### 响应状态码

| 状态码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 渠道管理 API

### 1. 获取渠道列表

**GET** `/api/channels`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| provider | string | 否 | 厂商筛选 (ALIBABA/BAIDU/TENCENT) |
| modelType | string | 否 | 模型类型筛选 |
| status | string | 否 | 状态筛选 (ACTIVE/INACTIVE) |
| page | int | 否 | 页码，默认0 |
| size | int | 否 | 每页数量，默认10 |
| sortBy | string | 否 | 排序字段，默认createdAt |
| sortDir | string | 否 | 排序方向 (asc/desc)，默认desc |

**响应示例**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "content": [
      {
        "id": 1,
        "name": "阿里云-通义千问",
        "provider": "ALIBABA",
        "providerName": "阿里云",
        "modelType": "TEXT_CHAT",
        "modelTypeName": "文本对话",
        "modelName": "qwen-turbo",
        "apiKeyMasked": "sk-****abcd",
        "status": "ACTIVE",
        "statusName": "启用",
        "createdAt": "2024-01-15T10:30:00",
        "updatedAt": "2024-01-15T10:30:00"
      }
    ],
    "totalElements": 1,
    "totalPages": 1,
    "size": 10,
    "number": 0
  }
}
```

### 2. 获取渠道详情

**GET** `/api/channels/{id}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 渠道ID |

**响应示例**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "name": "阿里云-通义千问",
    "provider": "ALIBABA",
    "providerName": "阿里云",
    "modelType": "TEXT_CHAT",
    "modelTypeName": "文本对话",
    "modelName": "qwen-turbo",
    "apiKeyMasked": "sk-****abcd",
    "endpoint": null,
    "status": "ACTIVE",
    "statusName": "启用",
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T10:30:00"
  }
}
```

### 3. 创建渠道

**POST** `/api/channels`

**请求体**:

```json
{
  "name": "阿里云-通义千问",
  "provider": "ALIBABA",
  "modelType": "TEXT_CHAT",
  "modelName": "qwen-turbo",
  "apiKey": "sk-your-api-key",
  "endpoint": null
}
```

**请求字段说明**:

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| name | string | 是 | 渠道名称 |
| provider | string | 是 | 厂商标识 |
| modelType | string | 是 | 模型类型 |
| modelName | string | 是 | 模型名称 |
| apiKey | string | 是 | API密钥 |
| endpoint | string | 否 | 自定义端点 |

### 4. 更新渠道

**PUT** `/api/channels/{id}`

**请求体**:

```json
{
  "name": "阿里云-通义千问-Pro",
  "modelName": "qwen-plus",
  "apiKey": "sk-new-api-key",
  "endpoint": null
}
```

### 5. 删除渠道

**DELETE** `/api/channels/{id}`

### 6. 切换渠道状态

**PUT** `/api/channels/{id}/toggle-status`

### 7. 测试渠道连通性

**POST** `/api/channels/{id}/test`

**响应示例**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "success": true,
    "message": "连通性测试成功，API Key有效",
    "responseTime": 156
  }
}
```

### 8. 获取可用渠道选项

**GET** `/api/channels/options`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| modelType | string | 是 | 模型类型 |

**响应示例**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "name": "阿里云-通义千问",
      "provider": "ALIBABA",
      "providerName": "阿里云",
      "modelType": "TEXT_CHAT",
      "modelName": "qwen-turbo"
    }
  ]
}
```

---

## 聊天 API

### 1. 发送聊天消息

**POST** `/api/chat/message`

**请求体**:

```json
{
  "channelId": 1,
  "message": "你好，请介绍一下你自己",
  "history": [
    {
      "role": "user",
      "content": "你好"
    },
    {
      "role": "assistant",
      "content": "你好！有什么可以帮助你的吗？"
    }
  ],
  "parameters": {
    "temperature": 0.7,
    "topP": 0.9,
    "maxTokens": 2048
  }
}
```

**响应示例**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "content": "你好！我是AI助手...",
    "promptTokens": 25,
    "completionTokens": 100,
    "totalTokens": 125,
    "responseTime": 1250
  }
}
```

### 2. 流式聊天 (SSE)

**GET** `/api/chat/stream`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| channelId | long | 是 | 渠道ID |
| message | string | 是 | 用户消息 |

**响应格式**: Server-Sent Events (text/event-stream)

### 3. 获取可用聊天模型

**GET** `/api/chat/models`

**响应示例**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "name": "阿里云-通义千问",
      "provider": "ALIBABA",
      "providerName": "阿里云",
      "modelType": "TEXT_CHAT",
      "modelName": "qwen-turbo"
    }
  ]
}
```

---

## 枚举值参考

### Provider (厂商)

| 值 | 说明 |
|-----|------|
| ALIBABA | 阿里云 |
| BAIDU | 百度 |
| TENCENT | 腾讯 |
| OPENAI | OpenAI |
| ANTHROPIC | Anthropic |

### ModelType (模型类型)

| 值 | 说明 |
|-----|------|
| TEXT_CHAT | 文本对话 |
| SPEECH_SYNTHESIS | 语音合成 |
| VIDEO_GENERATION | 视频生成 |
| VIDEO_UNDERSTANDING | 视频理解 |

### ChannelStatus (渠道状态)

| 值 | 说明 |
|-----|------|
| ACTIVE | 启用 |
| INACTIVE | 禁用 |

---

## 错误处理

当请求失败时，响应格式如下：

```json
{
  "code": 400,
  "message": "参数校验失败",
  "data": null,
  "timestamp": "2024-01-20T10:30:00"
}
```

常见错误码：

| 错误码 | 说明 |
|--------|------|
| 400 | 请求参数错误 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |