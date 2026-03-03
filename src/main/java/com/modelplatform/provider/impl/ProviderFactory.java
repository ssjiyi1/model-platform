package com.modelplatform.provider.impl;

import com.modelplatform.provider.ModelProvider;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 模型提供商工厂
 * 根据厂商标识获取对应的Provider实现
 */
@Component
public class ProviderFactory {

    private final Map<String, ModelProvider> providerMap;

    public ProviderFactory(List<ModelProvider> providers) {
        this.providerMap = new HashMap<>();
        for (ModelProvider provider : providers) {
            providerMap.put(provider.getProviderCode().toLowerCase(), provider);
        }
    }

    /**
     * 根据厂商标识获取Provider
     *
     * @param providerCode 厂商标识（如：alibaba, baidu, tencent）
     * @return ModelProvider实现
     */
    public ModelProvider getProvider(String providerCode) {
        ModelProvider provider = providerMap.get(providerCode.toLowerCase());
        if (provider == null) {
            throw new IllegalArgumentException("不支持的厂商: " + providerCode);
        }
        return provider;
    }

    /**
     * 检查厂商是否支持
     */
    public boolean isSupported(String providerCode) {
        return providerMap.containsKey(providerCode.toLowerCase());
    }
}