package com.gimnasio.ms_notificaciones.dto;

import java.time.Instant;
import java.util.Map;

//respuestas del microservicio
// <T> es el tipo de dato que se devuelve: un objeto individual o una lista
public class ApiResponse<T> {
    private boolean success;
    private T data;
    private ApiError error;
    private ApiMeta meta;

    // Getters y setters

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public ApiError getError() {
        return error;
    }

    public void setError(ApiError error) {
        this.error = error;
    }

    public ApiMeta getMeta() {
        return meta;
    }

    public void setMeta(ApiMeta meta) {
        this.meta = meta;
    }

    // Sub-clase con los detalles del error
    public static class ApiError {
        private final String code; // código del error
        private final String message; // mensaje general
        private final Map<String, String> details; // mensaje de cada error

        public ApiError(String code, String message, Map<String, String> details) {
            this.code = code;
            this.message = message;
            this.details = details;
        }

        public String getCode() {
            return code;
        }

        public String getMessage() {
            return message;
        }

        public Map<String, String> getDetails() {
            return details;
        }
    }

    // Sub-clase con datos de contexto de la respuesta
    public static class ApiMeta {
        private final String timestamp = Instant.now().toString(); // fecha y hora de la respuesta
        private final String apiVersion = "v1.0"; // versión de la API

        public String getTimestamp() {
            return timestamp;
        }

        public String getApiVersion() {
            return apiVersion;
        }
    }

    // Constructor 1: respuesta exitosa
    public ApiResponse(T data) {
        this.success = true;
        this.data = data;
        this.error = null;
        this.meta = new ApiMeta();
    }

    // Constructor 2: respuesta con error
    public ApiResponse(String code, String message, Map<String, String> details) {
        this.success = false;
        this.data = null;
        this.error = new ApiError(code, message, details);
        this.meta = new ApiMeta();
    }
}