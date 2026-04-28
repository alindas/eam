package com.eam.framework.aspectj;

import com.eam.common.annotation.Log;
import com.eam.framework.security.LoginUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

/**
 * 操作日志切面
 *
 * 【AOP（面向切面编程）是什么？】
 * AOP可以在不修改业务代码的情况下，在方法执行前后添加额外逻辑。
 *
 * 比喻：就像在高速公路的入口和出口设置收费站，
 * 车辆（业务方法）不需要改变行驶路线，收费站（切面）会自动拦截处理。
 *
 * 常见应用场景：
 * 1. 操作日志记录（本类的作用）
 * 2. 性能监控（记录方法执行时间）
 * 3. 权限校验
 * 4. 事务管理
 *
 * 【核心概念】
 * - 切面（Aspect）：包含切入点和通知的类
 * - 切入点（Pointcut）：定义在哪些方法上执行（本类通过@Log注解标识）
 * - 通知（Advice）：在切入点执行的逻辑
 *   - @Before：方法执行前
 *   - @AfterReturning：方法正常返回后
 *   - @AfterThrowing：方法抛出异常后
 *   - @Around：方法执行前后都可以控制
 *
 * 【ThreadLocal】
 * 用来记录方法开始执行的时间，以计算耗时。
 * ThreadLocal保证每个线程有自己的变量副本，线程安全。
 */
@Slf4j
@Aspect       // 标识这是一个切面类
@Component    // 注册为Spring Bean
@RequiredArgsConstructor
public class LogAspect {

    /**
     * ThreadLocal 用于存储方法开始执行的时间
     * 每个线程独立存储，线程安全
     */
    private static final ThreadLocal<Long> START_TIME = new ThreadLocal<>();

    /**
     * 方法执行前 - 记录开始时间
     *
     * @annotation(log) 表示拦截所有标注了@Log注解的方法
     * 参数名 "log" 对应注解对象，可以获取注解的属性值
     */
    @Before("@annotation(log)")
    public void doBefore(JoinPoint joinPoint, Log log) {
        START_TIME.set(System.currentTimeMillis());
    }

    /**
     * 方法正常返回后 - 记录成功日志
     *
     * @param joinPoint   连接点（包含方法信息、参数等）
     * @param log         @Log注解对象
     * @param result      方法的返回值
     */
    @AfterReturning(pointcut = "@annotation(log)", returning = "result")
    public void doAfterReturning(JoinPoint joinPoint, Log log, Object result) {
        handleLog(joinPoint, log, null, result);
    }

    /**
     * 方法抛出异常后 - 记录失败日志
     */
    @AfterThrowing(pointcut = "@annotation(log)", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, Log log, Exception e) {
        handleLog(joinPoint, log, e, null);
    }

    /**
     * 统一处理日志记录
     * 这里只是打印日志，实际项目中应该异步保存到数据库（sys_oper_log表）
     * 后续会在Service中实现保存到数据库的逻辑
     */
    private void handleLog(JoinPoint joinPoint, Log logAnnotation, Exception e, Object result) {
        try {
            // 计算方法执行耗时
            long costTime = System.currentTimeMillis() - START_TIME.get();

            // 获取当前登录用户
            String username = "unknown";
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
                username = loginUser.getUsername();
            }

            // 获取请求信息
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            String requestUrl = "";
            String requestMethod = "";
            String ip = "";
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                requestUrl = request.getRequestURI();
                requestMethod = request.getMethod();
                ip = request.getRemoteAddr();
            }

            // 获取方法信息
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            String className = joinPoint.getTarget().getClass().getName();
            String methodName = className + "." + method.getName() + "()";

            // 打印日志（后续改为保存到数据库）
            log.info("操作日志 | 模块: {} | 操作类型: {} | 操作人: {} | 方法: {} | URL: {} {} | IP: {} | 耗时: {}ms | 状态: {}",
                    logAnnotation.title(),
                    logAnnotation.businessType(),
                    username,
                    methodName,
                    requestMethod,
                    requestUrl,
                    ip,
                    costTime,
                    e == null ? "成功" : "失败: " + e.getMessage()
            );
        } catch (Exception ex) {
            log.error("记录操作日志时发生异常", ex);
        } finally {
            // 清除ThreadLocal，防止内存泄漏
            START_TIME.remove();
        }
    }
}
