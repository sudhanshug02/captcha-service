package com.example.captcha.dto;

public class CaptchaGenerateResponse {
    private String captchaId;
    private String question;
    private String imageBase64;
    private int expiresIn;

    public CaptchaGenerateResponse(String captchaId, String question, String imageBase64, int expiresIn) {
        this.captchaId = captchaId;
        this.question = question;
        this.imageBase64 = imageBase64;
        this.expiresIn = expiresIn;
    }

    public String getCaptchaId() { return captchaId; }
    public String getQuestion() { return question; }
    public String getImageBase64() { return imageBase64; }
    public int getExpiresIn() { return expiresIn; }
}
