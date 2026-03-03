package com.modelplatform.service.impl;

import com.modelplatform.dto.ChannelDTO;
import com.modelplatform.entity.Channel;
import com.modelplatform.enums.ChannelStatus;
import com.modelplatform.enums.ModelType;
import com.modelplatform.model.ModelModels.*;
import com.modelplatform.provider.ModelProvider;
import com.modelplatform.provider.impl.ProviderFactory;
import com.modelplatform.repository.ChannelRepository;
import com.modelplatform.service.ChatService;
import com.modelplatform.util.EncryptUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 聊天服务实现类
 */
@Service
public class ChatServiceImpl implements ChatService {

    private static final Logger logger = LoggerFactory.getLogger(ChatServiceImpl.class);

    private final ChannelRepository channelRepository;
    private final ProviderFactory providerFactory;
    private final EncryptUtil encryptUtil;

    public ChatServiceImpl(ChannelRepository channelRepository,
                          ProviderFactory providerFactory,
                          EncryptUtil encryptUtil) {
        this.channelRepository = channelRepository;
        this.providerFactory = providerFactory;
        this.encryptUtil = encryptUtil;
    }

    @Override
    public ChatResponse sendMessage(ChatRequest request) {
        Channel channel = getActiveChannel(request.getChannelId());
        ModelProvider provider = providerFactory.getProvider(
                channel.getProvider().getCode());

        // 解密API Key
        String apiKey = encryptUtil.decrypt(channel.getApiKey());
        String endpoint = channel.getEndpoint();

        // 设置模型名称
        request.setModelName(channel.getModelName());

        logger.info("发送聊天消息, 渠道: {}, 模型: {}",
                channel.getName(), channel.getModelName());

        return provider.chat(request, apiKey, endpoint);
    }

    @Override
    public void sendMessageStream(ChatRequest request,
                                  ModelProvider.StreamCallback callback) {
        Channel channel = getActiveChannel(request.getChannelId());
        ModelProvider provider = providerFactory.getProvider(
                channel.getProvider().getCode());

        // 解密API Key
        String apiKey = encryptUtil.decrypt(channel.getApiKey());
        String endpoint = channel.getEndpoint();

        // 设置模型名称
        request.setModelName(channel.getModelName());

        logger.info("发送流式聊天消息, 渠道: {}, 模型: {}",
                channel.getName(), channel.getModelName());

        provider.chatStream(request, apiKey, endpoint, callback);
    }

    @Override
    public List<ChannelDTO.Option> getAvailableModels() {
        List<Channel> channels = channelRepository.findByModelTypeAndStatus(
                ModelType.TEXT_CHAT, ChannelStatus.ACTIVE);

        return channels.stream().map(channel -> {
            ChannelDTO.Option option = new ChannelDTO.Option();
            option.setId(channel.getId());
            option.setName(channel.getName());
            option.setProvider(channel.getProvider());
            option.setProviderName(channel.getProvider().getDescription());
            option.setModelType(channel.getModelType());
            option.setModelName(channel.getModelName());
            return option;
        }).collect(Collectors.toList());
    }

    /**
     * 获取活跃的渠道
     */
    private Channel getActiveChannel(Long channelId) {
        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new RuntimeException("渠道不存在"));

        if (channel.getStatus() != ChannelStatus.ACTIVE) {
            throw new RuntimeException("渠道已禁用");
        }

        return channel;
    }
}