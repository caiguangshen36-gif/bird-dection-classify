package com.birdvision.admin;

import com.birdvision.common.BusinessException;
import com.birdvision.common.PageQuery;
import com.birdvision.common.PageResponse;
import com.birdvision.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class OperationLogService {

    private final OperationLogRepository operationLogRepository;
    private final UserRepository userRepository;

    public OperationLogService(OperationLogRepository operationLogRepository, UserRepository userRepository) {
        this.operationLogRepository = operationLogRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void record(
            String operatorUsername,
            String operation,
            String targetType,
            Long targetId,
            String detail) {
        OperationLog log = new OperationLog();
        log.setOperator(userRepository.findByUsername(operatorUsername)
                .orElseThrow(() -> BusinessException.badRequest("用户不存在")));
        log.setOperation(operation);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setDetail(limit(detail));
        operationLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public PageResponse<OperationLogView> list(int page, int size) {
        return PageResponse.from(operationLogRepository.findAll(PageQuery.of(page, size).toPageRequest())
                .map(log -> new OperationLogView(
                        log.getId(),
                        log.getOperator().getUsername(),
                        log.getOperation(),
                        log.getTargetType(),
                        log.getTargetId(),
                        log.getDetail(),
                        log.getCreatedAt())));
    }

    private String limit(String detail) {
        if (detail == null || detail.isBlank()) {
            return null;
        }
        String value = detail.trim();
        return value.length() <= 500 ? value : value.substring(0, 500);
    }

    public record OperationLogView(
            Long id,
            String operator,
            String operation,
            String targetType,
            Long targetId,
            String detail,
            LocalDateTime createdAt) {
    }
}
