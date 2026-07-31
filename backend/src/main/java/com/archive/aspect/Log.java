package com.archive.aspect;

import com.archive.common.OperationType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解
 * 标注在 Controller 方法上，由 OperationLogAspect 自动记录操作日志
 *
 * @author archive-system
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Log {

    /**
     * 操作类型
     */
    OperationType operationType();

    /**
     * 目标类型（如 Archive, Product, Project, User 等）
     */
    String targetType() default "";

    /**
     * 操作描述
     */
    String description() default "";
}
