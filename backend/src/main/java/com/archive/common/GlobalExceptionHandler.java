package com.archive.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 *
 * @author archive-system
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常
     *
     * @param e       BusinessException
     * @param request HttpServletRequest
     * @return Result
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.error("业务异常：URI={}, message={}", request.getRequestURI(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理认证异常（用户名或密码错误）
     *
     * @param e       BadCredentialsException
     * @param request HttpServletRequest
     * @return Result
     */
    @ExceptionHandler(BadCredentialsException.class)
    public Result<Void> handleBadCredentialsException(BadCredentialsException e, HttpServletRequest request) {
        log.error("认证失败：URI={}, message={}", request.getRequestURI(), e.getMessage());
        return Result.error(ResultCode.UNAUTHORIZED.getCode(), "用户名或密码错误");
    }

    /**
     * 处理权限不足异常
     *
     * @param e       AccessDeniedException
     * @param request HttpServletRequest
     * @return Result
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result<Void> handleAccessDeniedException(AccessDeniedException e, HttpServletRequest request) {
        log.error("权限不足：URI={}, message={}", request.getRequestURI(), e.getMessage());
        return Result.error(ResultCode.FORBIDDEN);
    }

    /**
     * 处理参数校验异常（@RequestBody 校验失败）
     *
     * @param e       MethodArgumentNotValidException
     * @param request HttpServletRequest
     * @return Result
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e,
                                                              HttpServletRequest request) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.error("参数校验失败：URI={}, message={}", request.getRequestURI(), message);
        return Result.error(ResultCode.BUSINESS_ERROR.getCode(), message);
    }

    /**
     * 处理参数校验异常（表单绑定校验失败）
     *
     * @param e       BindException
     * @param request HttpServletRequest
     * @return Result
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e, HttpServletRequest request) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.error("参数绑定失败：URI={}, message={}", request.getRequestURI(), message);
        return Result.error(ResultCode.BUSINESS_ERROR.getCode(), message);
    }

    /**
     * 处理参数校验异常（单个参数校验失败 @RequestParam）
     *
     * @param e       ConstraintViolationException
     * @param request HttpServletRequest
     * @return Result
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraintViolationException(ConstraintViolationException e,
                                                           HttpServletRequest request) {
        String message = e.getConstraintViolations().stream()
                .map(violation -> violation.getMessage())
                .collect(Collectors.joining("; "));
        log.error("参数校验失败：URI={}, message={}", request.getRequestURI(), message);
        return Result.error(ResultCode.BUSINESS_ERROR.getCode(), message);
    }

    /**
     * 处理请求参数缺失异常
     *
     * @param e       MissingServletRequestParameterException
     * @param request HttpServletRequest
     * @return Result
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<Void> handleMissingServletRequestParameterException(
            MissingServletRequestParameterException e, HttpServletRequest request) {
        log.error("请求参数缺失：URI={}, message={}", request.getRequestURI(), e.getMessage());
        return Result.error(ResultCode.BUSINESS_ERROR.getCode(), "缺少必要参数：" + e.getParameterName());
    }

    /**
     * 处理参数类型不匹配异常
     *
     * @param e       MethodArgumentTypeMismatchException
     * @param request HttpServletRequest
     * @return Result
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<Void> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        log.error("参数类型不匹配：URI={}, message={}", request.getRequestURI(), e.getMessage());
        return Result.error(ResultCode.BUSINESS_ERROR.getCode(), "参数类型不匹配：" + e.getName());
    }

    /**
     * 处理非法参数异常
     *
     * @param e       IllegalArgumentException
     * @param request HttpServletRequest
     * @return Result
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Result<Void> handleIllegalArgumentException(IllegalArgumentException e, HttpServletRequest request) {
        log.error("非法参数：URI={}, message={}", request.getRequestURI(), e.getMessage());
        return Result.error(ResultCode.BUSINESS_ERROR.getCode(), e.getMessage());
    }

    /**
     * 处理其他未捕获异常
     *
     * @param e       Exception
     * @param request HttpServletRequest
     * @return Result
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常：URI={}", request.getRequestURI(), e);
        return Result.error(ResultCode.BUSINESS_ERROR.getCode(), "系统异常，请联系管理员");
    }
}
