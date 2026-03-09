package com.ytt.sports.common.dto;

public class ApiResponse<T> {
  private int code;
  private String message;
  private T data;
  private long timestamp;

  public ApiResponse() {}
  public ApiResponse(int code, String message, T data) {
    this.code = code; this.message = message; this.data = data; this.timestamp = System.currentTimeMillis();
  }
  public static <T> ApiResponse<T> ok(T data) { return new ApiResponse<>(0, "OK", data); }
  public static <T> ApiResponse<T> error(int code, String msg) { return new ApiResponse<>(code, msg, null); }

  public int getCode() { return code; }
  public String getMessage() { return message; }
  public T getData() { return data; }
  public long getTimestamp() { return timestamp; }
  public void setCode(int code) { this.code = code; }
  public void setMessage(String message) { this.message = message; }
  public void setData(T data) { this.data = data; }
  public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
