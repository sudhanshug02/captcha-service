package com.example.captcha.service;

import com.example.captcha.dto.*;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class CaptchaService {

    private final Cache<String, String> cache;
    private final Random random = new Random();
    private final int ttlSeconds;

    public CaptchaService(@Value("${captcha.ttl-seconds:180}") int ttlSeconds) {
        this.ttlSeconds = ttlSeconds;
        this.cache = Caffeine.newBuilder()
                .expireAfterWrite(ttlSeconds, TimeUnit.SECONDS)
                .build();
    }

    public CaptchaGenerateResponse generate(boolean asImage, String difficulty) {
        String captchaId = UUID.randomUUID().toString();
        String question = generateQuestion(difficulty);
        String answer = eval(question);
        cache.put(captchaId, answer);
        String imageBase64 = asImage ? renderAsBase64(question) : null;
        return new CaptchaGenerateResponse(captchaId, question, imageBase64, ttlSeconds);
    }

    public CaptchaValidateResponse validate(String captchaId, String answer) {
        String correct = cache.getIfPresent(captchaId);
        if (correct == null) {
            return new CaptchaValidateResponse(false, "Expired or invalid CAPTCHA ID.");
        }
        if (correct.equals(answer.trim())) {
            cache.invalidate(captchaId);
            return new CaptchaValidateResponse(true, "CAPTCHA validated successfully.");
        }
        return new CaptchaValidateResponse(false, "Incorrect answer.");
    }

    private String generateQuestion(String difficulty) {
        int a, b;
        char op;
        switch (difficulty.toUpperCase()) {
            case "L2":
                a = 10 + random.nextInt(90);
                b = 10 + random.nextInt(90);
                break;
            default:
                a = random.nextInt(10);
                b = random.nextInt(10);
        }
        char[] ops = {'+', '-', '*'};
        op = ops[random.nextInt(ops.length)];
        return a + " " + op + " " + b;
    }

    private String eval(String expr) {
        String[] parts = expr.split(" ");
        int a = Integer.parseInt(parts[0]);
        int b = Integer.parseInt(parts[2]);
        return switch (parts[1]) {
            case "+" -> String.valueOf(a + b);
            case "-" -> String.valueOf(a - b);
            case "*" -> String.valueOf(a * b);
            default -> "0";
        };
    }

    private String renderAsBase64(String text) {
        int width = 120;
        int height = 50;
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = img.createGraphics();
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        g2d.drawString(text, 10, 30);
        g2d.dispose();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(img, "png", baos);
            return Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (Exception e) {
            return null;
        }
    }
}
