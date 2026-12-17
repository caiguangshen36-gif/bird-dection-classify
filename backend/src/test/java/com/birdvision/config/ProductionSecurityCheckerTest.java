package com.birdvision.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductionSecurityCheckerTest {

    @Test
    void productionRejectsTheDevelopmentJwtSecret() {
        assertThatThrownBy(() -> new ProductionSecurityChecker(ProductionSecurityChecker.DEV_JWT_SECRET))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("生产环境禁止使用默认 JWT 密钥");
        assertThatThrownBy(() -> new ProductionSecurityChecker("dev-only-another-secret-value-32b"))
                .isInstanceOf(IllegalStateException.class);
        assertThatCode(() -> new ProductionSecurityChecker("production-jwt-secret-must-be-32-bytes"))
                .doesNotThrowAnyException();
    }
}
