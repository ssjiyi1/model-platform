package com.modelplatform.enums;

/**
 * 模型类型枚举
 */
public enum ModelType {

    TEXT_CHAT("TEXT_CHAT", "文本对话"),
    SPEECH_SYNTHESIS("SPEECH_SYNTHESIS", "语音合成"),
    VIDEO_GENERATION("VIDEO_GENERATION", "视频生成"),
    VIDEO_UNDERSTANDING("VIDEO_UNDERSTANDING", "视频理解");

    private final String code;
    private final String description;

    ModelType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static ModelType fromCode(String code) {
        for (ModelType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown model type: " + code);
    }
}