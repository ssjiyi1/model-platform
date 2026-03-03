package com.modelplatform.entity;

import com.modelplatform.enums.ChannelStatus;
import com.modelplatform.enums.ModelType;
import com.modelplatform.enums.Provider;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 渠道配置实体
 */
@Data
@Entity
@Table(name = "channel")
public class Channel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 渠道名称
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * 厂商标识
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Provider provider;

    /**
     * API密钥（加密存储）
     */
    @Column(nullable = false, length = 500)
    private String apiKey;

    /**
     * 模型类型
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ModelType modelType;

    /**
     * 模型名称
     */
    @Column(nullable = false, length = 100)
    private String modelName;

    /**
     * API端点（可选）
     */
    @Column(length = 500)
    private String endpoint;

    /**
     * 渠道状态
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ChannelStatus status = ChannelStatus.ACTIVE;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}