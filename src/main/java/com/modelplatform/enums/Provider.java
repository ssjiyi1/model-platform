package com.modelplatform.enums;

/**
 * 模型提供商枚举
 */
public enum Provider {

    ALIBABA("alibaba", "阿里云"),
    BAIDU("baidu", "百度"),
    TENCENT("tencent", "腾讯"),
    OPENAI("openai", "OpenAI"),
    ANTHROPIC("anthropic", "Anthropic"),
    CUSTOM("custom", "自定义");

    private final String code;
    private final String description;

    Provider(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static Provider fromCode(String code) {
        for (Provider provider : values()) {
            if (provider.code.equalsIgnoreCase(code)) {
                return provider;
            }
        }
        throw new IllegalArgumentException("Unknown provider: " + code);
    }
}