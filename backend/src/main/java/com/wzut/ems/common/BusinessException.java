package com.wzut.ems.common;

import lombok.Getter;

/**
 * 业务异常：Service 层校验不通过时抛出，由全局异常处理器转换为统一返回格式。
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 对应的 HTTP / 业务状态码 */
    private final int code;

    public BusinessException(String message) {
        this(400, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
