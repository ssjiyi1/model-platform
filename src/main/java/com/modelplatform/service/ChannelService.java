package com.modelplatform.service;

import com.modelplatform.dto.ChannelDTO;
import com.modelplatform.entity.Channel;
import com.modelplatform.enums.ChannelStatus;
import com.modelplatform.enums.ModelType;
import com.modelplatform.enums.Provider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 渠道服务接口
 */
public interface ChannelService {

    /**
     * 分页查询渠道列表
     */
    Page<ChannelDTO.ListResponse> getChannelList(Provider provider, ModelType modelType,
                                                   ChannelStatus status, Pageable pageable);

    /**
     * 获取渠道详情
     */
    ChannelDTO.DetailResponse getChannelDetail(Long id);

    /**
     * 创建渠道
     */
    ChannelDTO.DetailResponse createChannel(ChannelDTO.CreateRequest request);

    /**
     * 更新渠道
     */
    ChannelDTO.DetailResponse updateChannel(Long id, ChannelDTO.UpdateRequest request);

    /**
     * 删除渠道
     */
    void deleteChannel(Long id);

    /**
     * 切换渠道状态
     */
    ChannelDTO.DetailResponse toggleStatus(Long id);

    /**
     * 测试渠道连通性
     */
    ChannelDTO.TestResult testConnection(Long id);

    /**
     * 获取指定模型类型的可用渠道选项
     */
    List<ChannelDTO.Option> getAvailableChannels(ModelType modelType);

    /**
     * 获取渠道实体（内部使用）
     */
    Channel getChannelEntity(Long id);
}