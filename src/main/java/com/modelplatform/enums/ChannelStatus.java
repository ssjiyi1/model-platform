package com.modelplatform.enums;

/**
 * 渠道状态枚举
 */
public enum ChannelStatus {

    ACTIVE("ACTIVE", "启用"),
    INACTIVE("INACTIVE", "禁用");

    private final String code;
    private final String description;

    ChannelStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static ChannelStatus fromCode(String code) {
        for (ChannelStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown channel status: " + code);
    }
}