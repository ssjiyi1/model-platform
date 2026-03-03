package com.modelplatform.provider.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.modelplatform.model.ModelModels.*;
import com.modelplatform.provider.ModelProvider;
import okhttp3.*;
import okhttp3.sse.EventSource;
import okhttp3.sse.EventSourceListener;
import okhttp3.sse.EventSources;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 阿里云模型提供商实现
 * 支持通义千问、CosyVoice等阿里云模型服务
 */
@Component
public class AlibabaModelProvider implements ModelProvider {

    private static final Logger logger = LoggerFactory.getLogger(AlibabaModelProvider.class);
    private static final String PROVIDER_CODE = "alibaba";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    // 默认端点
    private static final String DEFAULT_CHAT_ENDPOINT = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";
    private static final String DEFAULT_SPEECH_ENDPOINT = "https://nls-gateway-cn-shanghai.aliyuncs.com/stream/v1/tts";

    public AlibabaModelProvider(OkHttpClient httpClient, ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public String getProviderCode() {
        return PROVIDER_CODE;
    }

    @Override
    public ChatResponse chat(ChatRequest request, String apiKey, String endpoint) {
        long startTime = System.currentTimeMillis();
        String url = endpoint != null ? endpoint : DEFAULT_CHAT_ENDPOINT;

        try {
            // 构建请求体 - 阿里云DashScope API格式
            Map<String, Object> requestBody = new HashMap<>();
            Map<String, Object> input = new HashMap<>();
            List<Map<String, String>> messages = new ArrayList<>();

            // 添加历史消息
            if (request.getHistory() != null) {
                for (ChatRequest.Message msg : request.getHistory()) {
                    Map<String, String> message = new HashMap<>();
                    message.put("role", msg.getRole());
                    message.put("content", msg.getContent());
                    messages.add(message);
                }
            }

            // 添加当前消息
            Map<String, String> currentMessage = new HashMap<>();
            currentMessage.put("role", "user");
            currentMessage.put("content", request.getMessage());
            messages.add(currentMessage);

            input.put("messages", messages);
            requestBody.put("input", input);

            // 添加模型参数（从request中获取，需要ChatRequest添加modelName字段）
            // 阿里云模型名称需要小写，如 qwen-turbo, qwen-plus, qwen-max
            String modelName = request.getModelName();
            if (modelName != null && !modelName.isEmpty()) {
                // 转换为小写，处理 Qwen-Turbo -> qwen-turbo
                modelName = modelName.toLowerCase();
                requestBody.put("model", modelName);
            } else {
                requestBody.put("model", "qwen-turbo"); // 默认模型
            }

            // 添加参数
            Map<String, Object> parameters = new HashMap<>();
            if (request.getParameters() != null) {
                ChatRequest.ChatParameters params = request.getParameters();
                parameters.put("temperature", params.getTemperature());
                parameters.put("top_p", params.getTopP());
                parameters.put("max_tokens", params.getMaxTokens());
            }
            requestBody.put("parameters", parameters);

            // 构建HTTP请求
            String jsonBody = objectMapper.writeValueAsString(requestBody);
            logger.debug("阿里云请求体: {}", jsonBody);
            Request httpRequest = new Request.Builder()
                    .url(url)
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .addHeader("Content-Type", "application/json")
                    .post(RequestBody.create(jsonBody, JSON))
                    .build();

            // 发送请求
            try (Response response = httpClient.newCall(httpRequest).execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "无响应体";
                    logger.error("阿里云API请求失败, 状态码: {}, 响应: {}", response.code(), errorBody);
                    throw new RuntimeException("API请求失败: " + response.code() + ", 错误: " + errorBody);
                }

                String responseBody = response.body().string();
                JsonNode root = objectMapper.readTree(responseBody);

                ChatResponse chatResponse = new ChatResponse();
                chatResponse.setContent(root.path("output").path("text").asText());
                chatResponse.setResponseTime(System.currentTimeMillis() - startTime);

                // 解析token使用情况
                JsonNode usage = root.path("usage");
                if (!usage.isMissingNode()) {
                    chatResponse.setPromptTokens(usage.path("input_tokens").asInt());
                    chatResponse.setCompletionTokens(usage.path("output_tokens").asInt());
                    chatResponse.setTotalTokens(usage.path("total_tokens").asInt());
                }

                return chatResponse;
            }

        } catch (Exception e) {
            logger.error("阿里云对话请求失败", e);
            throw new RuntimeException("对话请求失败: " + e.getMessage());
        }
    }

    @Override
    public void chatStream(ChatRequest request, String apiKey, String endpoint,
                           StreamCallback callback) {
        String url = endpoint != null ? endpoint : DEFAULT_CHAT_ENDPOINT;

        try {
            // 构建请求体 - 阿里云DashScope API格式
            Map<String, Object> requestBody = new HashMap<>();
            Map<String, Object> input = new HashMap<>();
            List<Map<String, String>> messages = new ArrayList<>();

            // 添加历史消息
            if (request.getHistory() != null) {
                for (ChatRequest.Message msg : request.getHistory()) {
                    Map<String, String> message = new HashMap<>();
                    message.put("role", msg.getRole());
                    message.put("content", msg.getContent());
                    messages.add(message);
                }
            }

            // 添加当前消息
            Map<String, String> currentMessage = new HashMap<>();
            currentMessage.put("role", "user");
            currentMessage.put("content", request.getMessage());
            messages.add(currentMessage);

            input.put("messages", messages);
            requestBody.put("input", input);

            // 添加模型参数
            // 阿里云模型名称需要小写，如 qwen-turbo, qwen-plus, qwen-max
            String modelName = request.getModelName();
            if (modelName != null && !modelName.isEmpty()) {
                // 转换为小写，处理 Qwen-Turbo -> qwen-turbo
                modelName = modelName.toLowerCase();
                requestBody.put("model", modelName);
            } else {
                requestBody.put("model", "qwen-turbo"); // 默认模型
            }

            // 流式参数
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("incremental_output", true);
            if (request.getParameters() != null) {
                ChatRequest.ChatParameters params = request.getParameters();
                parameters.put("temperature", params.getTemperature());
                parameters.put("top_p", params.getTopP());
                parameters.put("max_tokens", params.getMaxTokens());
            }
            requestBody.put("parameters", parameters);

            String jsonBody = objectMapper.writeValueAsString(requestBody);
            logger.debug("阿里云流式请求体: {}", jsonBody);
            Request httpRequest = new Request.Builder()
                    .url(url)
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("X-DashScope-SSE", "enable")
                    .post(RequestBody.create(jsonBody, JSON))
                    .build();

            // 创建SSE监听器
            EventSource.Factory factory = EventSources.createFactory(httpClient);
            factory.newEventSource(httpRequest, new EventSourceListener() {
                @Override
                public void onEvent(EventSource eventSource, String id, String type, String data) {
                    try {
                        JsonNode root = objectMapper.readTree(data);
                        String content = root.path("output").path("text").asText();
                        if (!content.isEmpty()) {
                            callback.onMessage(content);
                        }
                    } catch (Exception e) {
                        logger.warn("解析SSE消息失败", e);
                    }
                }

                @Override
                public void onClosed(EventSource eventSource) {
                    callback.onComplete();
                }

                @Override
                public void onFailure(EventSource eventSource, Throwable t, Response response) {
                    callback.onError(new Exception(t));
                }
            });

        } catch (Exception e) {
            logger.error("流式对话请求失败", e);
            callback.onError(e);
        }
    }

    @Override
    public SpeechResponse synthesize(SpeechRequest request, String apiKey, String endpoint) {
        // TODO: 实现语音合成
        throw new UnsupportedOperationException("语音合成功能正在开发中");
    }

    @Override
    public List<VoiceOption> getVoices(String apiKey, String endpoint) {
        // 返回预设音色列表
        List<VoiceOption> voices = new ArrayList<>();

        VoiceOption v1 = new VoiceOption();
        v1.setId("xiaoyun");
        v1.setName("小云");
        v1.setDescription("温柔女声 · 自然亲切");
        voices.add(v1);

        VoiceOption v2 = new VoiceOption();
        v2.setId("xiaoming");
        v2.setName("小明");
        v2.setDescription("阳光男声 · 活力四射");
        voices.add(v2);

        VoiceOption v3 = new VoiceOption();
        v3.setId("xiaoya");
        v3.setName("小雅");
        v3.setDescription("甜美女声 · 可爱活泼");
        voices.add(v3);

        return voices;
    }

    @Override
    public VideoGenerationResponse generateVideo(VideoGenerationRequest request,
                                                  String apiKey, String endpoint) {
        // TODO: 实现视频生成
        throw new UnsupportedOperationException("视频生成功能正在开发中");
    }

    @Override
    public VideoGenerationResponse getVideoProgress(String taskId, String apiKey, String endpoint) {
        // TODO: 实现视频生成进度查询
        throw new UnsupportedOperationException("视频生成功能正在开发中");
    }

    @Override
    public VideoUnderstandingResponse analyzeVideo(VideoUnderstandingRequest request,
                                                    String apiKey, String endpoint) {
        // TODO: 实现视频理解
        throw new UnsupportedOperationException("视频理解功能正在开发中");
    }

    @Override
    public VideoQAResponse videoQA(VideoQARequest request, String apiKey, String endpoint) {
        // TODO: 实现视频问答
        throw new UnsupportedOperationException("视频问答功能正在开发中");
    }

    @Override
    public boolean testConnection(String apiKey, String endpoint) {
        try {
            // 使用阿里云模型列表API验证API Key有效性
            String url = "https://dashscope.aliyuncs.com/api/v1/models";

            Request httpRequest = new Request.Builder()
                    .url(url)
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .get()
                    .build();

            try (Response response = httpClient.newCall(httpRequest).execute()) {
                if (response.isSuccessful()) {
                    logger.info("阿里云API Key验证成功");
                    return true;
                } else if (response.code() == 401 || response.code() == 403) {
                    logger.warn("阿里云API Key无效或已过期, 状态码: {}", response.code());
                    return false;
                } else {
                    logger.warn("阿里云连通性测试失败, 状态码: {}", response.code());
                    return false;
                }
            }
        } catch (Exception e) {
            logger.error("阿里云连通性测试异常", e);
            return false;
        }
    }
}