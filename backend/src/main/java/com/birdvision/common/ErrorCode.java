package com.birdvision.common;

public enum ErrorCode {

    BAD_REQUEST(400, "BAD_REQUEST"),
    UNAUTHORIZED(401, "UNAUTHORIZED"),
    FORBIDDEN(403, "FORBIDDEN"),
    PAYLOAD_TOO_LARGE(413, "PAYLOAD_TOO_LARGE"),
    TOO_MANY_REQUESTS(429, "TOO_MANY_REQUESTS"),
    INTERNAL_ERROR(500, "INTERNAL_ERROR"),
    BAD_GATEWAY(502, "BAD_GATEWAY");

    private final int status;
    private final String code;

    ErrorCode(int status, String code) {
        this.status = status;
        this.code = code;
    }

    public int status() {
        return status;
    }

    public String code() {
        return code;
    }
}
