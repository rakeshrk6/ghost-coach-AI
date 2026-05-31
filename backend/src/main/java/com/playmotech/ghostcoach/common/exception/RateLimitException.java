package com.playmotech.ghostcoach.common.exception;

public class RateLimitException extends RuntimeException {
    public RateLimitException() {
        super("Gemini free tier rate limit reached");
    }
}
