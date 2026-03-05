package com.orchestrator.engine;

import com.orchestrator.core.ExecutionContext;
import com.orchestrator.core.SingleTask;
import com.orchestrator.policy.ExceptionHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 异常处理引擎
 */
@Slf4j
@Component
public class ExceptionHandlerEngine {

    private final List<ExceptionHandler> globalExceptionHandlers = new ArrayList<>();

    /**
     * 注册全局异常处理器
     */
    public void registerExceptionHandler(ExceptionHandler handler) {
        globalExceptionHandlers.add(handler);
    }

    /**
     * 处理异常
     */
    public Exception handleException(SingleTask task, Exception exception, ExecutionContext context) {
        log.error("Exception occurred in task: {}, message: {}", task.getName(), exception.getMessage());

        // 查找匹配的异常处理器
        ExceptionHandler handler = findExceptionHandler(exception.getClass());

        if (handler != null) {
            return processException(handler, task, exception, context);
        }

        // 默认处理
        return exception;
    }

    /**
     * 查找匹配的异常处理器
     */
    private ExceptionHandler findExceptionHandler(Class<? extends Throwable> exceptionClass) {
        for (ExceptionHandler handler : globalExceptionHandlers) {
            if (handler.getExceptionType() != null &&
                handler.getExceptionType().isAssignableFrom(exceptionClass)) {
                return handler;
            }
        }
        return null;
    }

    /**
     * 处理异常
     */
    private Exception processException(ExceptionHandler handler, SingleTask task, Exception exception, ExecutionContext context) {
        // 记录日志
        if (handler.isLogError()) {
            log.error("Exception handler triggered for task: {}, level: {}",
                task.getName(), handler.getLogLevel(), exception);
        }

        // 调用自定义处理器
        if (handler.getHandlerBeanName() != null) {
            try {
                Object handlerBean = context.getBean(handler.getHandlerBeanName(), Object.class);
                // 这里可以通过反射调用处理方法
                log.info("Executing custom exception handler for task: {}", task.getName());
            } catch (Exception e) {
                log.error("Exception handler execution failed", e);
            }
        }

        // 如果不继续执行，抛出异常
        if (!handler.isContinueExecution()) {
            return exception;
        }

        return null;
    }
}
