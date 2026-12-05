package com.example.career_pilot.common.exception;

import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.career_pilot.common.api.ApiResponse;

@RestControllerAdvice 
public class GlobalExceptionHandler {

  @ExceptionHandler(BusinessException.class)
  public ApiResponse<Void> handleBusiness(BusinessException ex) {
      return ApiResponse.fail(ex.getCode(), ex.getMessage());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ApiResponse<Void> handleValidation(MethodArgumentNotValidException ex) {
    String message = ex.getBindingResult().getFieldErrors().stream()
    .findFirst()
    .map(e -> e.getField() + "：" + e.getDefaultMessage())
    .orElse("请求参数不合法");
    return ApiResponse.fail("VALIDATION_ERROR", message);
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ApiResponse<Void> handleAccessDenied(AccessDeniedException ex) {
    return ApiResponse.fail("FORBIDDEN", "没有权限执行此操作");
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ApiResponse<Void> handleUnreadable(HttpMessageNotReadableException ex) {
    return ApiResponse.fail("VALIDATION_ERROR", "请求数据格式不合法或枚举值无效");
  }

  @ExceptionHandler(Exception.class) 
  public ApiResponse<Void> handleUnknown(Exception ex) {
    return ApiResponse.fail("INTERNAL_ERROR", "系统繁忙，请稍后重试");
  }

}
