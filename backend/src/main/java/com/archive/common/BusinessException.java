package com.archive.common;

import lombok.Getter;

/**
 * 自定义业务异常
 *
 * @author archive-system
 */
@Getter
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 错误状态码
     */
    private final Integer code;

    /**
     * 构造业务异常（默认业务错误码）
     *
     * @param message 异常信息
     */
    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.BUSINESS_ERROR.getCode();
    }

    /**
     * 构造业务异常（自定义状态码）
     *
     * @param code    状态码
     * @param message 异常信息
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 构造业务异常（使用 ResultCode 枚举）
     *
     * @param resultCode 状态码枚举
     */
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    /**
     * 构造业务异常（使用 ResultCode 枚举 + 自定义消息）
     *
     * @param resultCode 状态码枚举
     * @param message    自定义异常信息
     */
    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    /**
     * 构造业务异常
     *
     * @param message 异常信息
     * @param cause   原始异常
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.code = ResultCode.BUSINESS_ERROR.getCode();
    }
}
