package com.digital.culture.common.exception;

import com.digital.culture.common.result.Result;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice // 全局捕获Controller层异常
public class GlobalExceptionHandler {

    // 捕获参数校验异常（如@NotBlank）
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<?> handleValidException(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldError().getDefaultMessage();
        return Result.fail(msg);
    }

    // 捕获所有其他异常
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        return Result.fail("系统异常：" + e.getMessage());
    }

    // 捕获JWT解析异常
    @ExceptionHandler(ExpiredJwtException.class)
    public Result<?> handleJwtExpiredException(ExpiredJwtException e) {
        return Result.fail("Token已过期，请重新登录");
    }

    // 捕获JWT签名异常
    @ExceptionHandler(SignatureException.class)
    public Result<?> handleJwtSignatureException(SignatureException e) {
        return Result.fail("Token签名无效");
    }
}