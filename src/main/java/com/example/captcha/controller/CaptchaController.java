package com.example.captcha.controller;

import com.example.captcha.dto.*;
import com.example.captcha.service.CaptchaService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/captcha")
@CrossOrigin
public class CaptchaController {

    private final CaptchaService captchaService;

    public CaptchaController(CaptchaService captchaService) {
        this.captchaService = captchaService;
    }

    @PostMapping("/generate")
    public CaptchaGenerateResponse generate(@RequestBody CaptchaGenerateRequest request) {
        return captchaService.generate(request.isAsImage(), request.getDifficulty());
    }

    @PostMapping("/validate")
    public CaptchaValidateResponse validate(@RequestBody CaptchaValidateRequest request) {
        return captchaService.validate(request.getCaptchaId(), request.getAnswer());
    }
}
