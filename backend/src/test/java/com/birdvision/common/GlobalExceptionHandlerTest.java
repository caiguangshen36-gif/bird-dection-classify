package com.birdvision.common;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void businessErrorKeepsItsCodeAndMessage() {
        var response = handler.handleBusiness(BusinessException.badRequest("用户名或密码错误"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().code()).isEqualTo("BAD_REQUEST");
        assertThat(response.getBody().message()).isEqualTo("用户名或密码错误");
    }

    @Test
    void unexpectedErrorHidesSensitiveDetails() {
        Logger logger = (Logger) LoggerFactory.getLogger(GlobalExceptionHandler.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            var response = handler.handleUnexpected(new RuntimeException(
                    "password=secret Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiJ9.signatureextra C:\\Users\\Lenovo\\uploads\\bird.jpg"));

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
            assertThat(response.getBody().code()).isEqualTo("INTERNAL_ERROR");
            assertThat(response.getBody().message()).isEqualTo("服务器内部错误");
            assertThat(appender.list).isNotEmpty();
            String logged = appender.list.get(0).getFormattedMessage();
            assertThat(logged).contains("RuntimeException");
            assertThat(logged).doesNotContain("secret");
            assertThat(logged).doesNotContain("eyJ");
            assertThat(logged).doesNotContain("C:\\Users");
        } finally {
            logger.detachAppender(appender);
        }
    }

    @Test
    void sanitizerRemovesSecretsAndPaths() {
        String sanitized = LogSanitizer.sanitize(
                "password=secret Bearer abc.def token: eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiJ9.signatureextra C:\\Users\\Lenovo\\uploads\\a.jpg /app/uploads/2026/a.jpg");

        assertThat(sanitized).doesNotContain("secret");
        assertThat(sanitized).doesNotContain("eyJ");
        assertThat(sanitized).contains("Bearer [redacted]");
        assertThat(sanitized).contains("[path]");
        assertThat(sanitized).doesNotContain("C:\\Users");
        assertThat(sanitized).doesNotContain("/app/uploads");
    }
}
