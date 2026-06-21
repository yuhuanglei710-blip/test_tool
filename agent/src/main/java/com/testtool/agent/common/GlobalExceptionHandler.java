package com.testtool.agent.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 代理统一异常处理：把校验/状态/系统异常收敛为 R.fail。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public R<Void> handleBiz(RuntimeException e) {
        log.warn("操作失败: {}", e.getMessage());
        return R.fail(e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public R<Void> handle(Exception e) {
        log.error("代理异常", e);
        return R.fail("代理异常: " + e.getMessage());
    }
}
