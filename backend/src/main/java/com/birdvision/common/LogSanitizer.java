package com.birdvision.common;

import java.util.regex.Pattern;

public final class LogSanitizer {

    private static final Pattern BEARER =
            Pattern.compile("(?i)bearer\\s+[A-Za-z0-9\\-._~+/=]+");
    private static final Pattern JWT =
            Pattern.compile("eyJ[A-Za-z0-9_-]{8,}\\.[A-Za-z0-9_-]{8,}\\.[A-Za-z0-9_-]{8,}");
    private static final Pattern SECRET_ASSIGNMENT =
            Pattern.compile("(?i)(password|passwd|pwd|secret|token)\\s*[=:]\\s*\\S+");
    private static final Pattern WINDOWS_PATH =
            Pattern.compile("[A-Za-z]:\\\\[^\\s\"']+");
    private static final Pattern UPLOAD_PATH =
            Pattern.compile("/app/uploads/[^\\s\"']+");

    private LogSanitizer() {
    }

    public static String sanitize(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        String sanitized = BEARER.matcher(text).replaceAll("Bearer [redacted]");
        sanitized = JWT.matcher(sanitized).replaceAll("[redacted]");
        sanitized = SECRET_ASSIGNMENT.matcher(sanitized).replaceAll("$1=[redacted]");
        sanitized = WINDOWS_PATH.matcher(sanitized).replaceAll("[path]");
        sanitized = UPLOAD_PATH.matcher(sanitized).replaceAll("[path]");
        return sanitized;
    }
}
