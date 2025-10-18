package com.example.captcha.dto;

public class CaptchaValidateResponse {
    private boolean success;
    private String message;

    public CaptchaValidateResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
}
