package com.modelplatform.service.impl;

import com.modelplatform.dto.ChannelDTO;
import com.modelplatform.entity.Channel;
import com.modelplatform.enums.ChannelStatus;
import com.modelplatform.enums.ModelType;
import com.modelplatform.enums.Provider;
import com.modelplatform.exception.BusinessException;
import com.modelplatform.provider.ModelProvider;
import com.modelplatform.provider.impl.ProviderFactory;
import com.modelplatform.repository.ChannelRepository;
import com.modelplatform.service.ChannelService;
import com.modelplatform.util.EncryptUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 渠道服务实现类
 */
@Service
public class ChannelServiceImpl implements ChannelService {

    private static final Logger logger = LoggerFactory.getLogger(ChannelServiceImpl.class);

    private final ChannelRepository channelRepository;
    private final EncryptUtil encryptUtil;
    private final ProviderFactory providerFactory;

    public ChannelServiceImpl(ChannelRepository channelRepository, EncryptUtil encryptUtil, ProviderFactory providerFactory) {
        this.channelRepository = channelRepository;
        this.encryptUtil = encryptUtil;
        this.providerFactory = providerFactory;
    }

    @Override
    public Page<ChannelDTO.ListResponse> getChannelList(Provider provider, ModelType modelType,
                                                          ChannelStatus status, Pageable pageable) {
        Page<Channel> channels = channelRepository.findByFilters(provider, modelType, status, pageable);
        return channels.map(this::toListResponse);
    }

    @Override
    public ChannelDTO.DetailResponse getChannelDetail(Long id) {
        Channel channel = getChannelEntity(id);
        return toDetailResponse(channel);
    }

    @Override
    @Transactional
    public ChannelDTO.DetailResponse createChannel(ChannelDTO.CreateRequest request) {
        // 检查名称是否已存在
        if (channelRepository.existsByName(request.getName())) {
            throw new BusinessException("渠道名称已存在");
        }

        Channel channel = new Channel();
        channel.setName(request.getName());
        channel.setProvider(request.getProvider());
        channel.setApiKey(encryptUtil.encrypt(request.getApiKey()));
        channel.setModelType(request.getModelType());
        channel.setModelName(request.getModelName());
        channel.setEndpoint(request.getEndpoint());
        channel.setStatus(ChannelStatus.ACTIVE);

        channel = channelRepository.save(channel);
        logger.info("创建渠道成功: {}", channel.getName());

        return toDetailResponse(channel);
    }

    @Override
    @Transactional
    public ChannelDTO.DetailResponse updateChannel(Long id, ChannelDTO.UpdateRequest request) {
        Channel channel = getChannelEntity(id);

        // 检查名称是否被其他渠道使用
        if (channelRepository.existsByNameAndIdNot(request.getName(), id)) {
            throw new BusinessException("渠道名称已被使用");
        }

        channel.setName(request.getName());
        channel.setModelName(request.getModelName());
        channel.setEndpoint(request.getEndpoint());

        // 如果提供了新的API Key，则更新
        if (request.getApiKey() != null && !request.getApiKey().isEmpty()) {
            channel.setApiKey(encryptUtil.encrypt(request.getApiKey()));
        }

        channel = channelRepository.save(channel);
        logger.info("更新渠道成功: {}", channel.getName());

        return toDetailResponse(channel);
    }

    @Override
    @Transactional
    public void deleteChannel(Long id) {
        Channel channel = getChannelEntity(id);
        channelRepository.delete(channel);
        logger.info("删除渠道成功: {}", channel.getName());
    }

    @Override
    @Transactional
    public ChannelDTO.DetailResponse toggleStatus(Long id) {
        Channel channel = getChannelEntity(id);
        ChannelStatus newStatus = channel.getStatus() == ChannelStatus.ACTIVE
                ? ChannelStatus.INACTIVE : ChannelStatus.ACTIVE;
        channel.setStatus(newStatus);
        channel = channelRepository.save(channel);
        logger.info("切换渠道状态: {} -> {}", channel.getName(), newStatus);
        return toDetailResponse(channel);
    }

    @Override
    public ChannelDTO.TestResult testConnection(Long id) {
        Channel channel = getChannelEntity(id);
        ChannelDTO.TestResult result = new ChannelDTO.TestResult();

        try {
            long startTime = System.currentTimeMillis();

            // 解密API Key
            String decryptedKey = encryptUtil.decrypt(channel.getApiKey());
            if (decryptedKey == null || decryptedKey.isEmpty()) {
                throw new Exception("API Key解密失败");
            }

            // 获取对应的Provider并测试连通性
            ModelProvider provider = providerFactory.getProvider(channel.getProvider().getCode());
            boolean success = provider.testConnection(decryptedKey, channel.getEndpoint());

            long responseTime = System.currentTimeMillis() - startTime;

            if (success) {
                result.setSuccess(true);
                result.setMessage("连通性测试成功，API Key有效");
                result.setResponseTime(responseTime);
                logger.info("渠道连通性测试成功: {}", channel.getName());
            } else {
                result.setSuccess(false);
                result.setMessage("连通性测试失败，API Key无效或已过期");
                result.setResponseTime(responseTime);
                logger.warn("渠道连通性测试失败: {}", channel.getName());
            }

        } catch (Exception e) {
            logger.error("连通性测试失败: {}", e.getMessage());
            result.setSuccess(false);
            result.setMessage("连通性测试失败: " + e.getMessage());
        }

        return result;
    }

    @Override
    public List<ChannelDTO.Option> getAvailableChannels(ModelType modelType) {
        List<Channel> channels = channelRepository.findByModelTypeAndStatus(modelType, ChannelStatus.ACTIVE);
        return channels.stream().map(this::toOption).collect(Collectors.toList());
    }

    @Override
    public Channel getChannelEntity(Long id) {
        return channelRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "渠道不存在"));
    }

    /**
     * 转换为列表响应
     */
    private ChannelDTO.ListResponse toListResponse(Channel channel) {
        ChannelDTO.ListResponse response = new ChannelDTO.ListResponse();
        BeanUtils.copyProperties(channel, response);
        response.setProviderName(channel.getProvider().getDescription());
        response.setModelTypeName(channel.getModelType().getDescription());
        response.setApiKeyMasked(encryptUtil.maskApiKey(
                encryptUtil.decrypt(channel.getApiKey())));
        response.setStatusName(channel.getStatus().getDescription());
        return response;
    }

    /**
     * 转换为详情响应
     */
    private ChannelDTO.DetailResponse toDetailResponse(Channel channel) {
        ChannelDTO.DetailResponse response = new ChannelDTO.DetailResponse();
        BeanUtils.copyProperties(channel, response);
        response.setProviderName(channel.getProvider().getDescription());
        response.setModelTypeName(channel.getModelType().getDescription());
        response.setApiKeyMasked(encryptUtil.maskApiKey(
                encryptUtil.decrypt(channel.getApiKey())));
        response.setStatusName(channel.getStatus().getDescription());
        return response;
    }

    /**
     * 转换为选项
     */
    private ChannelDTO.Option toOption(Channel channel) {
        ChannelDTO.Option option = new ChannelDTO.Option();
        option.setId(channel.getId());
        option.setName(channel.getName());
        option.setProvider(channel.getProvider());
        option.setProviderName(channel.getProvider().getDescription());
        option.setModelType(channel.getModelType());
        option.setModelName(channel.getModelName());
        return option;
    }
}