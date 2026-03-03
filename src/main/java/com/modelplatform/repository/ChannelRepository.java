package com.modelplatform.repository;

import com.modelplatform.entity.Channel;
import com.modelplatform.enums.ChannelStatus;
import com.modelplatform.enums.ModelType;
import com.modelplatform.enums.Provider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 渠道Repository
 */
@Repository
public interface ChannelRepository extends JpaRepository<Channel, Long> {

    /**
     * 根据状态查询渠道列表
     */
    List<Channel> findByStatus(ChannelStatus status);

    /**
     * 根据模型类型查询启用的渠道
     */
    List<Channel> findByModelTypeAndStatus(ModelType modelType, ChannelStatus status);

    /**
     * 根据厂商和状态查询渠道
     */
    List<Channel> findByProviderAndStatus(Provider provider, ChannelStatus status);

    /**
     * 根据名称模糊查询
     */
    Page<Channel> findByNameContaining(String name, Pageable pageable);

    /**
     * 多条件筛选查询
     */
    @Query("SELECT c FROM Channel c WHERE " +
           "(:provider IS NULL OR c.provider = :provider) AND " +
           "(:modelType IS NULL OR c.modelType = :modelType) AND " +
           "(:status IS NULL OR c.status = :status)")
    Page<Channel> findByFilters(
            @Param("provider") Provider provider,
            @Param("modelType") ModelType modelType,
            @Param("status") ChannelStatus status,
            Pageable pageable);

    /**
     * 检查名称是否存在
     */
    boolean existsByName(String name);

    /**
     * 检查名称是否存在（排除指定ID）
     */
    boolean existsByNameAndIdNot(String name, Long id);
}