package com.birdvision.common;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

public record PageQuery(int page, int size) {

    public static PageQuery of(int page, int size) {
        if (page < 0) {
            throw BusinessException.badRequest("页码不能小于 0");
        }
        if (size < 1 || size > 50) {
            throw BusinessException.badRequest("每页数量必须为 1 至 50");
        }
        return new PageQuery(page, size);
    }

    public PageRequest toPageRequest() {
        return toPageRequest(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    public PageRequest toPageRequest(Sort sort) {
        return PageRequest.of(page, size, sort);
    }
}
