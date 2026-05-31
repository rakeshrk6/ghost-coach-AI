package com.playmotech.ghostcoach.common;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;

    public ApiResponse() {}

    public ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public T getData() { return data; }
    public void setData(T data) { this.data = data; }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, null, data);
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null);
    }

    public interface SuccessStep<T> { MessageStep<T> withSuccess(boolean success); }
    public interface MessageStep<T> { DataStep<T>    withMessage(String message); }
    public interface DataStep<T>    { BuildStep<T>   withData(T data); }
    public interface BuildStep<T>   { ApiResponse<T> build(); }

    public static class Builder<T> implements SuccessStep<T>, MessageStep<T>, DataStep<T>, BuildStep<T> {

        private boolean success;
        private String message;
        private T data;

        private Builder() {}

        public static <T> SuccessStep<T> response() { return new Builder<>(); }

        @Override public MessageStep<T> withSuccess(boolean success) { this.success = success; return this; }
        @Override public DataStep<T>    withMessage(String message)  { this.message = message; return this; }
        @Override public BuildStep<T>   withData(T data)             { this.data = data; return this; }

        @Override
        public ApiResponse<T> build() {
            return new ApiResponse<>(success, message, data);
        }
    }
}
