package com.modelplatform.service;

import com.modelplatform.dto.ChannelDTO;
import com.modelplatform.model.ModelModels.*;
import com.modelplatform.provider.ModelProvider;

import java.util.List;

/**
 * 聊天服务接口
 */
public interface ChatService {

    /**
     * 发送聊天消息
     */
    ChatResponse sendMessage(ChatRequest request);

    /**
     * 流式聊天（SSE）
     */
    void sendMessageStream(ChatRequest request, ModelProvider.StreamCallback callback);

    /**
     * 获取可用的聊天模型列表
     */
    List<ChannelDTO.Option> getAvailableModels();
}