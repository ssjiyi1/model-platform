package com.modelplatform.provider.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.modelplatform.model.ModelModels.*;
import com.modelplatform.provider.ModelProvider;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 百度模型提供商实现
 * 支持文心一言等百度模型服务
 */
@Component
public class BaiduModelProvider implements ModelProvider {

    private static final Logger logger = LoggerFactory.getLogger(BaiduModelProvider.class);
    private static final String PROVIDER_CODE = "baidu";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    private static final String DEFAULT_CHAT_ENDPOINT = "https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/completions";

    public BaiduModelProvider(OkHttpClient httpClient, ObjectMapper objectMapper) {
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
            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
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

            requestBody.put("messages", messages);

            // 添加参数
            if (request.getParameters() != null) {
                ChatRequest.ChatParameters params = request.getParameters();
                requestBody.put("temperature", params.getTemperature());
                requestBody.put("top_p", params.getTopP());
                requestBody.put("max_output_tokens", params.getMaxTokens());
            }

            // 构建HTTP请求（百度需要将access_token放到URL中）
            String jsonBody = objectMapper.writeValueAsString(requestBody);
            String requestUrl = url + "?access_token=" + apiKey;

            Request httpRequest = new Request.Builder()
                    .url(requestUrl)
                    .addHeader("Content-Type", "application/json")
                    .post(RequestBody.create(jsonBody, JSON))
                    .build();

            // 发送请求
            try (Response response = httpClient.newCall(httpRequest).execute()) {
                if (!response.isSuccessful()) {
                    throw new RuntimeException("API请求失败: " + response.code());
                }

                String responseBody = response.body().string();
                JsonNode root = objectMapper.readTree(responseBody);

                ChatResponse chatResponse = new ChatResponse();
                chatResponse.setContent(root.path("result").asText());
                chatResponse.setResponseTime(System.currentTimeMillis() - startTime);

                return chatResponse;
            }

        } catch (Exception e) {
            logger.error("百度对话请求失败", e);
            throw new RuntimeException("对话请求失败: " + e.getMessage());
        }
    }

    @Override
    public void chatStream(ChatRequest request, String apiKey, String endpoint,
                           StreamCallback callback) {
        // 百度流式输出实现
        logger.info("百度流式输出暂不支持，使用普通对话");
        try {
            ChatResponse response = chat(request, apiKey, endpoint);
            callback.onMessage(response.getContent());
            callback.onComplete();
        } catch (Exception e) {
            callback.onError(e);
        }
    }

    @Override
    public SpeechResponse synthesize(SpeechRequest request, String apiKey, String endpoint) {
        throw new UnsupportedOperationException("百度语音合成功能正在开发中");
    }

    @Override
    public List<VoiceOption> getVoices(String apiKey, String endpoint) {
        List<VoiceOption> voices = new ArrayList<>();

        VoiceOption v1 = new VoiceOption();
        v1.setId("bd_yujie");
        v1.setName("度逸捷");
        v1.setDescription("专业男声");
        voices.add(v1);

        VoiceOption v2 = new VoiceOption();
        v2.setId("bd_xiaomei");
        v2.setName("度小美");
        v2.setDescription("甜美女声");
        voices.add(v2);

        return voices;
    }

    @Override
    public VideoGenerationResponse generateVideo(VideoGenerationRequest request,
                                                  String apiKey, String endpoint) {
        throw new UnsupportedOperationException("百度视频生成功能正在开发中");
    }

    @Override
    public VideoGenerationResponse getVideoProgress(String taskId, String apiKey, String endpoint) {
        throw new UnsupportedOperationException("百度视频生成功能正在开发中");
    }

    @Override
    public VideoUnderstandingResponse analyzeVideo(VideoUnderstandingRequest request,
                                                    String apiKey, String endpoint) {
        throw new UnsupportedOperationException("百度视频理解功能正在开发中");
    }

    @Override
    public VideoQAResponse videoQA(VideoQARequest request, String apiKey, String endpoint) {
        throw new UnsupportedOperationException("百度视频问答功能正在开发中");
    }

    @Override
    public boolean testConnection(String apiKey, String endpoint) {
        try {
            // 百度使用access_token验证，通过获取模型列表来验证
            // 如果apiKey是有效的access_token，应该能成功调用API
            String url = "https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/completions?access_token=" + apiKey;

            // 发送一个简单的请求验证token有效性
            Map<String, Object> requestBody = new HashMap<>();
            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> testMessage = new HashMap<>();
            testMessage.put("role", "user");
            testMessage.put("content", "hi");
            messages.add(testMessage);
            requestBody.put("messages", messages);

            String jsonBody = objectMapper.writeValueAsString(requestBody);
            Request httpRequest = new Request.Builder()
                    .url(url)
                    .addHeader("Content-Type", "application/json")
                    .post(RequestBody.create(jsonBody, JSON))
                    .build();

            try (Response response = httpClient.newCall(httpRequest).execute()) {
                if (response.isSuccessful()) {
                    logger.info("百度API Key验证成功");
                    return true;
                } else if (response.code() == 401 || response.code() == 403) {
                    logger.warn("百度API Key无效或已过期, 状态码: {}", response.code());
                    return false;
                } else {
                    // 其他错误可能是因为模型参数等问题，但key本身可能是有效的
                    String responseBody = response.body() != null ? response.body().string() : "";
                    if (responseBody.contains("invalid access token") || responseBody.contains("access token expired")) {
                        logger.warn("百度API Key无效或已过期");
                        return false;
                    }
                    // 其他情况假设key有效
                    logger.info("百度API Key验证成功（状态码: {}）", response.code());
                    return true;
                }
            }
        } catch (Exception e) {
            logger.error("百度连通性测试异常", e);
            return false;
        }
    }
}