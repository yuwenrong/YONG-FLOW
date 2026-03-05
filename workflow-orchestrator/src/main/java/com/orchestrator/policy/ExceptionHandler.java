package com.orchestrator.policy;

import lombok.Data;

/**
 * 异常处理策略
 */
@Data
public class ExceptionHandler {
    /**
     * 异常类型
     */
    private Class<? extends Throwable> exceptionType;

    /**
     * 处理器Bean名称
     */
    private String handlerBeanName;

    /**
     * 处理器方法名称
     */
    private String handlerMethodName;

    /**
     * 是否继续执行
     */
    private boolean continueExecution = false;

    /**
     * 错误消息模板
     */
    private String errorMessageTemplate;

    /**
     * 是否记录日志
     */
    private boolean logError = true;

    /**
     * 日志级别
     */
    private String logLevel = "ERROR";
}
