package com.birdvision.admin;

import com.birdvision.common.ApiResponse;
import com.birdvision.common.BusinessException;
import com.birdvision.common.PageQuery;
import com.birdvision.common.PageResponse;
import com.birdvision.user.User;
import com.birdvision.user.UserRepository;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserRepository userRepository;
    private final OperationLogService operationLogService;

    public AdminUserController(UserRepository userRepository, OperationLogService operationLogService) {
        this.userRepository = userRepository;
        this.operationLogService = operationLogService;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public ApiResponse<PageResponse<UserView>> list(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        String keyword = usernameKeyword(username);
        PageQuery query = PageQuery.of(page, size);
        return ApiResponse.ok(PageResponse.from(userRepository.findAll((root, criteria, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (keyword != null) {
                predicates.add(builder.like(builder.lower(root.get("username")), keyword, '\\'));
            }
            if (enabled != null) {
                predicates.add(builder.equal(root.get("enabled"), enabled));
            }
            return predicates.isEmpty()
                    ? builder.conjunction()
                    : builder.and(predicates.toArray(Predicate[]::new));
        }, query.toPageRequest()).map(this::toView)));
    }

    @PutMapping("/{id}/status")
    @Transactional
    public ApiResponse<UserView> updateStatus(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> BusinessException.badRequest("用户不存在"));
        if (!request.enabled() && user.getUsername().equals(authentication.getName())) {
            throw BusinessException.badRequest("不能禁用当前登录账号");
        }
        user.setEnabled(request.enabled());
        User saved = userRepository.save(user);
        operationLogService.record(
                authentication.getName(),
                "UPDATE_USER_STATUS",
                "USER",
                saved.getId(),
                (request.enabled() ? "启用用户 " : "禁用用户 ") + saved.getUsername());
        return ApiResponse.ok("用户状态已更新", toView(saved));
    }

    private String usernameKeyword(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        String trimmed = username.trim();
        if (trimmed.length() > 50) {
            throw BusinessException.badRequest("用户名过长");
        }
        String escaped = trimmed.toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }

    private UserView toView(User user) {
        return new UserView(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getRole().name(),
                user.isEnabled(),
                user.getLastLoginAt(),
                user.getCreatedAt());
    }

    public record UpdateStatusRequest(@NotNull(message = "用户状态不能为空") Boolean enabled) {
    }

    public record UserView(
            Long id,
            String username,
            String nickname,
            String role,
            boolean enabled,
            LocalDateTime lastLoginAt,
            LocalDateTime createdAt) {
    }
}
