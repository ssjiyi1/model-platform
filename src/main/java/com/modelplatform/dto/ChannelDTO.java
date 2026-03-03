package com.modelplatform.dto;

import com.modelplatform.enums.ChannelStatus;
import com.modelplatform.enums.ModelType;
import com.modelplatform.enums.Provider;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 渠道DTO类
 */
public class ChannelDTO {

    /**
     * 创建渠道请求
     */
    @Data
    public static class CreateRequest {
        @NotBlank(message = "渠道名称不能为空")
        private String name;

        @NotNull(message = "厂商不能为空")
        private Provider provider;

        @NotBlank(message = "API Key不能为空")
        private String apiKey;

        @NotNull(message = "模型类型不能为空")
        private ModelType modelType;

        @NotBlank(message = "模型名称不能为空")
        private String modelName;

        private String endpoint;
    }

    /**
     * 更新渠道请求
     */
    @Data
    public static class UpdateRequest {
        @NotBlank(message = "渠道名称不能为空")
        private String name;

        private String apiKey;

        @NotBlank(message = "模型名称不能为空")
        private String modelName;

        private String endpoint;
    }

    /**
     * 渠道列表响应
     */
    @Data
    public static class ListResponse {
        private Long id;
        private String name;
        private Provider provider;
        private String providerName;
        private ModelType modelType;
        private String modelTypeName;
        private String modelName;
        private String apiKeyMasked;
        private ChannelStatus status;
        private String statusName;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    /**
     * 渠道详情响应
     */
    @Data
    public static class DetailResponse {
        private Long id;
        private String name;
        private Provider provider;
        private String providerName;
        private String apiKeyMasked;
        private ModelType modelType;
        private String modelTypeName;
        private String modelName;
        private String endpoint;
        private ChannelStatus status;
        private String statusName;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    /**
     * 渠道选项（用于下拉选择）
     */
    @Data
    public static class Option {
        private Long id;
        private String name;
        private Provider provider;
        private String providerName;
        private ModelType modelType;
        private String modelName;
    }

    /**
     * 连通性测试响应
     */
    @Data
    public static class TestResult {
        private boolean success;
        private String message;
        private Long responseTime;
    }
}