package com.ytt.sports.common.handler;

import com.ytt.sports.common.dto.ApiResponse;
import com.ytt.sports.common.exception.BizException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
@lombok.extern.slf4j.Slf4j
public class GlobalExceptionHandler {
  @ExceptionHandler(BizException.class)
  public org.springframework.http.ResponseEntity<ApiResponse<Void>> handleBiz(BizException e) {
    log.warn("BizException: {}", e.getMessage());
    int code = e.getCode();
    return org.springframework.http.ResponseEntity.status(code)
        .body(ApiResponse.error(code, e.getMessage()));
  }

  @ExceptionHandler(ResponseStatusException.class)
  public org.springframework.http.ResponseEntity<ApiResponse<Void>> handleStatus(ResponseStatusException e) {
    log.warn("ResponseStatusException: status={}, reason={}", e.getStatus(), e.getReason());
    int code = e.getStatus().value();
    String msg = e.getReason() != null ? e.getReason() : e.getMessage();
    return org.springframework.http.ResponseEntity.status(code)
        .body(ApiResponse.error(code, msg));
  }

  @ExceptionHandler(Exception.class)
  public org.springframework.http.ResponseEntity<ApiResponse<Void>> handleOther(Exception e) {
    log.error("Unhandled Exception", e);
    int code = HttpStatus.INTERNAL_SERVER_ERROR.value();
    return org.springframework.http.ResponseEntity.status(code)
        .body(ApiResponse.error(code, "服务器错误"));
  }
}
