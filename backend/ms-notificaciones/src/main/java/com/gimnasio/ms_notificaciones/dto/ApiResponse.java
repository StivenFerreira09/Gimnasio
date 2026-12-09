package com.gimnasio.ms_notificaciones.dto;

import java.time.Instant;
import java.util.Map;

public class ApiResponse<T> {
    private boolean success;
    private T data;
    private ApiError error;
    private ApiMeta meta;

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
    public ApiError getError() { return error; }
    public void setError(ApiError error) { this.error = error; }
    public ApiMeta getMeta() { return meta; }
    public void setMeta(ApiMeta meta) { this.meta = meta; }

    public static class ApiError {
        private final String code;
        private final String message;
        private final Map<String, String> details;
        public ApiError(String code, String message, Map<String, String> details) {
            this.code = code; this.message = message; this.details = details;
        }
        public String getCode() { return code; }
        public String getMessage() { return message; }
        public Map<String, String> getDetails() { return details; }
    }

    public static class ApiMeta {
        private final String timestamp = Instant.now().toString();
        private final String apiVersion = "v1.0";
        public String getTimestamp() { return timestamp; }
        public String getApiVersion() { return apiVersion; }
    }

    public ApiResponse(T data) {
        this.success = true; this.data = data; this.error = null; this.meta = new ApiMeta();
    }

    public ApiResponse(String code, String message, Map<String, String> details) {
        this.success = false; this.data = null; this.error = new ApiError(code, message, details);
        this.meta = new ApiMeta();
    }
}
