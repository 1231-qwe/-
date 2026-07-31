package com.archive.aspect;

import com.archive.common.OperationType;
import com.archive.service.OperationLogService;
import com.archive.utils.SecurityUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

/**
 * 操作日志切面
 * 拦截带有 @Log 注解的方法，自动记录操作日志到 operation_log 表
 *
 * @author archive-system
 */
@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private OperationLogService operationLogService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 环绕通知：拦截带有 @Log 注解的方法
     *
     * @param joinPoint   连接点
     * @param logAnnotation 日志注解
     * @return 方法执行结果
     * @throws Throwable 异常
     */
    @Around("@annotation(logAnnotation)")
    public Object around(ProceedingJoinPoint joinPoint, Log logAnnotation) throws Throwable {
        Object result = joinPoint.proceed();

        // 方法执行成功后记录日志
        try {
            recordOperationLog(joinPoint, logAnnotation, result);
        } catch (Exception e) {
            log.error("记录操作日志失败: {}", e.getMessage());
        }

        return result;
    }

    /**
     * 记录操作日志
     *
     * @param joinPoint     连接点
     * @param logAnnotation 日志注解
     * @param result        方法返回结果
     */
    private void recordOperationLog(ProceedingJoinPoint joinPoint, Log logAnnotation, Object result) {
        // 获取操作类型
        OperationType operationType = logAnnotation.operationType();
        String targetType = logAnnotation.targetType();
        String description = logAnnotation.description();

        // 获取方法参数
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String methodName = method.getDeclaringClass().getSimpleName() + "." + method.getName();
        Object[] args = joinPoint.getArgs();

        // 序列化参数为 JSON
        String content = description.isEmpty() ? methodName : description;
        String newValue = null;
        try {
            if (args != null && args.length > 0) {
                // 只序列化非 HttpServletRequest/Response 的参数
                StringBuilder sb = new StringBuilder();
                for (Object arg : args) {
                    if (arg != null && !arg.getClass().getName().startsWith("jakarta.servlet")
                            && !arg.getClass().getName().startsWith("org.springframework")) {
                        sb.append(objectMapper.writeValueAsString(arg));
                    }
                }
                if (sb.length() > 0) {
                    newValue = sb.toString();
                }
            }
        } catch (Exception e) {
            log.warn("序列化方法参数失败: {}", e.getMessage());
        }

        // 提取目标ID（尝试从参数中获取 id）
        Long targetId = extractTargetId(args);

        // 获取客户端 IP
        String ipAddress = getClientIp();

        // 获取当前用户ID
        Long userId = null;
        try {
            userId = SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            log.debug("无法获取当前用户ID（可能是未认证操作）");
        }

        // 记录日志
        operationLogService.recordLog(
                userId,
                operationType.getCode(),
                targetType,
                targetId,
                content,
                null,
                newValue
        );
    }

    /**
     * 从方法参数中提取目标ID
     *
     * @param args 方法参数
     * @return 目标ID，无法提取时返回 null
     */
    private Long extractTargetId(Object[] args) {
        if (args == null || args.length == 0) {
            return null;
        }
        for (Object arg : args) {
            if (arg instanceof Long) {
                return (Long) arg;
            }
            // 尝试从 DTO 中获取 ID 字段
            if (arg != null) {
                try {
                    // 检查是否有 getId 方法
                    var idMethod = arg.getClass().getMethod("getArchiveId");
                    Object id = idMethod.invoke(arg);
                    if (id instanceof Long) {
                        return (Long) id;
                    }
                } catch (Exception ignored) {
                    // 没有 getArchiveId 方法，继续尝试
                }
                try {
                    var idMethod = arg.getClass().getMethod("getUserId");
                    Object id = idMethod.invoke(arg);
                    if (id instanceof Long) {
                        return (Long) id;
                    }
                } catch (Exception ignored) {
                    // 没有 getUserId 方法
                }
                try {
                    var idMethod = arg.getClass().getMethod("getProductId");
                    Object id = idMethod.invoke(arg);
                    if (id instanceof Long) {
                        return (Long) id;
                    }
                } catch (Exception ignored) {
                    // 没有 getProductId 方法
                }
                try {
                    var idMethod = arg.getClass().getMethod("getProjectId");
                    Object id = idMethod.invoke(arg);
                    if (id instanceof Long) {
                        return (Long) id;
                    }
                } catch (Exception ignored) {
                    // 没有 getProjectId 方法
                }
            }
        }
        return null;
    }

    /**
     * 获取客户端 IP 地址
     *
     * @return IP 地址
     */
    private String getClientIp() {
        try {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String ip = request.getHeader("X-Forwarded-For");
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getHeader("X-Real-IP");
                }
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getRemoteAddr();
                }
                return ip;
            }
        } catch (Exception e) {
            log.debug("获取客户端IP失败: {}", e.getMessage());
        }
        return null;
    }
}
