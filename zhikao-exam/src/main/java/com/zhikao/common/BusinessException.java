package com.zhikao.common;

/**
 * 业务异常：Service 层校验不通过时抛出，由 Servlet 捕获并转换为页面提示。
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
