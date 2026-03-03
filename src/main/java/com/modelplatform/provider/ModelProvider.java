package com.modelplatform.provider;

import com.modelplatform.model.ModelModels.*;

import java.util.List;

/**
 * 模型提供商统一接口
 * 使用策略模式和适配器模式，屏蔽不同厂商的API差异
 */
public interface ModelProvider {

    /**
     * 获取提供商标识
     */
    String getProviderCode();

    /**
     * 文本对话
     */
    ChatResponse chat(ChatRequest request, String apiKey, String endpoint);

    /**
     * 流式对话（SSE）
     */
    void chatStream(ChatRequest request, String apiKey, String endpoint,
                    StreamCallback callback);

    /**
     * 语音合成
     */
    SpeechResponse synthesize(SpeechRequest request, String apiKey, String endpoint);

    /**
     * 获取可用音色列表
     */
    List<VoiceOption> getVoices(String apiKey, String endpoint);

    /**
     * 视频生成
     */
    VideoGenerationResponse generateVideo(VideoGenerationRequest request,
                                          String apiKey, String endpoint);

    /**
     * 查询视频生成进度
     */
    VideoGenerationResponse getVideoProgress(String taskId, String apiKey, String endpoint);

    /**
     * 视频理解/分析
     */
    VideoUnderstandingResponse analyzeVideo(VideoUnderstandingRequest request,
                                            String apiKey, String endpoint);

    /**
     * 视频问答
     */
    VideoQAResponse videoQA(VideoQARequest request, String apiKey, String endpoint);

    /**
     * 测试连通性
     */
    boolean testConnection(String apiKey, String endpoint);

    /**
     * 流式回调接口
     */
    interface StreamCallback {
        void onMessage(String content);
        void onComplete();
        void onError(Exception e);
    }
}