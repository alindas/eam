package com.eam.common.exception;

import com.eam.common.core.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 *
 * 【核心概念】
 * 在Spring MVC中，如果Controller或Service抛出异常且没有被捕获，
 * 默认会返回一个丑陋的错误页面或500错误。
 *
 * 全局异常处理器可以统一拦截所有异常，转换为友好的JSON响应。
 *
 * 【注解说明】
 * @RestControllerAdvice = @ControllerAdvice + @ResponseBody
 * - @ControllerAdvice：标记这是一个全局异常处理类，作用于所有Controller
 * - @ResponseBody：返回值自动转为JSON
 *
 * @ExceptionHandler(XxxException.class)：指定处理哪种异常
 * 当Controller抛出对应类型的异常时，会自动调用标注了此注解的方法
 *
 * @Slf4j 是Lombok提供的注解，自动生成日志对象 log
 * 等价于：private static final Logger log = LoggerFactory.getLogger(当前类.class);
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理自定义业务异常
     * 当Service层 throw new BusinessException("xxx") 时会进入这里
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e, HttpServletRequest request) {
        // 记录日志（包含请求URL和异常信息，方便排查问题）
        log.error("业务异常 - 请求地址: {}, 错误信息: {}", request.getRequestURI(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理参数校验异常（@RequestBody 参数校验失败时抛出）
     *
     * 例如DTO中定义了：
     * @NotBlank(message = "用户名不能为空")
     * private String username;
     *
     * 如果前端没传username，Spring会自动抛出MethodArgumentNotValidException
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidationException(MethodArgumentNotValidException e) {
        // 获取第一个校验失败的字段和错误信息
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError != null ? fieldError.getDefaultMessage() : "参数校验失败";
        log.warn("参数校验失败: {}", message);
        return Result.error(400, message);
    }

    /**
     * 处理参数绑定异常（表单参数绑定失败时抛出）
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError != null ? fieldError.getDefaultMessage() : "参数绑定失败";
        log.warn("参数绑定失败: {}", message);
        return Result.error(400, message);
    }

    /**
     * 处理请求方式不支持异常
     * 例如：接口只支持POST请求，但前端发了GET请求
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Result<Void> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        log.warn("不支持的请求方式: {}", e.getMethod());
        return Result.error(405, "不支持'" + e.getMethod() + "'请求方式");
    }

    /**
     * 处理所有未被上面方法捕获的异常（兜底处理）
     *
     * 【注意】
     * 这是最后的防线，捕获所有Exception。
     * 生产环境中不应该将详细错误信息返回给前端（安全风险），
     * 只返回通用的"系统异常"信息，详细信息记录到日志中。
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常 - 请求地址: {}", request.getRequestURI(), e);
        return Result.error("系统异常，请联系管理员");
    }
}
