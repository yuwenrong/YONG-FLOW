package com.orchestrator.core;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * 执行上下文
 */
@Data
public class ExecutionContext {
    /**
     * 上下文数据
     */
    private Map<String, Object> contextData = new HashMap<>();

    /**
     * Spring Bean获取器
     */
    private Function<String, Object> beanProvider;

    /**
     * 获取上下文数据
     */
    public <T> T get(String key, Class<T> type) {
        Object value = contextData.get(key);
        if (value != null && type.isInstance(value)) {
            return type.cast(value);
        }
        return null;
    }

    /**
     * 设置上下文数据
     */
    public void put(String key, Object value) {
        contextData.put(key, value);
    }

    /**
     * 获取Spring Bean
     */
    public <T> T getBean(String beanName, Class<T> type) {
        if (beanProvider != null) {
            Object bean = beanProvider.apply(beanName);
            if (bean != null && type.isInstance(bean)) {
                return type.cast(bean);
            }
        }
        return null;
    }
}
