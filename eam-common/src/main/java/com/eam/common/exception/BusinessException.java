package com.eam.common.exception;

import lombok.Getter;

/**
 * 自定义业务异常类
 *
 * 【为什么需要自定义异常？】
 * Java内置的异常（如NullPointerException、IllegalArgumentException）
 * 是针对编程错误的，不适合表达业务错误（如"用户名已存在"、"库存不足"）。
 *
 * 自定义异常可以：
 * 1. 携带业务相关的错误码和错误信息
 * 2. 被全局异常处理器捕获并转换为统一的JSON响应
 * 3. 让代码的意图更清晰
 *
 * 【使用方式】
 * 在Service层发现业务异常时直接抛出：
 * throw new BusinessException("用户名已存在");
 * throw new BusinessException(401, "登录已过期，请重新登录");
 *
 * 【继承关系】
 * RuntimeException（运行时异常）不需要在方法签名中用throws声明，
 * 使用起来更方便。
 * Exception → RuntimeException → BusinessException
 */
@Getter  // Lombok：只生成getter方法（异常信息只读，不需要setter）
public class BusinessException extends RuntimeException {

    /**
     * 错误码（HTTP状态码或自定义业务码）
     */
    private final int code;

    /**
     * 只传错误信息，默认错误码500
     *
     * @param message 错误信息
     */
    public BusinessException(String message) {
        // super(message) 调用父类RuntimeException的构造方法
        super(message);
        this.code = 500;
    }

    /**
     * 同时传入错误码和错误信息
     *
     * @param code    错误码
     * @param message 错误信息
     */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
