package com.avi.aiimagegenerator.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        String baseUrl,
        String uploadDir,
        Jwt jwt,
        Ai ai,
        Admin admin
) {
    public AppProperties {
        if (uploadDir == null || uploadDir.isBlank()) {
            uploadDir = "uploads";
        }
    }

    public record Jwt(String secret, long expirationMs) {
    }

    public record Ai(String provider, OpenAi openai) {
    }

    public record OpenAi(String apiKey, String model) {
    }

    public record Admin(String email, String password, String name) {
    }
}
