package com.birdvision.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
public class ProductionSecurityChecker {

    static final String DEV_JWT_SECRET = "dev-only-change-this-jwt-secret-32-bytes";

    public ProductionSecurityChecker(@Value("${app.jwt.secret}") String jwtSecret) {
        if (jwtSecret == null
                || jwtSecret.isBlank()
                || DEV_JWT_SECRET.equals(jwtSecret)
                || jwtSecret.startsWith("dev-only")) {
            throw new IllegalStateException("生产环境禁止使用默认 JWT 密钥");
        }
    }
}
