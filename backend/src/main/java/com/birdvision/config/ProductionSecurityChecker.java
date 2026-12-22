package com.birdvision.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * 默认密钥兜底检查：在「非 dev / 非 test」环境一律校验 JWT 密钥，
 * 禁止使用空白或仓库里的默认密钥。改为白名单豁免（原为黑名单 @Profile("prod")，
 * 漏设 profile 即裸奔）。
 */
@Component
@Profile("!dev & !test")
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
