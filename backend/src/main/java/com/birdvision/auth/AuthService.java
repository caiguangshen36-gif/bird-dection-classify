package com.birdvision.auth;

import com.birdvision.common.BusinessException;
import com.birdvision.security.JwtService;
import com.birdvision.user.User;
import com.birdvision.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final LoginAttemptLimiter loginAttemptLimiter;
    private final boolean registrationEnabled;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            LoginAttemptLimiter loginAttemptLimiter,
            @Value("${app.auth.registration-enabled:true}") boolean registrationEnabled) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.loginAttemptLimiter = loginAttemptLimiter;
        this.registrationEnabled = registrationEnabled;
    }

    @Transactional
    public AuthResult register(String username, String password, String nickname) {
        if (!registrationEnabled) {
            throw BusinessException.badRequest("当前未开放注册");
        }
        String normalizedUsername = username.trim();
        if (userRepository.existsByUsername(normalizedUsername)) {
            throw BusinessException.badRequest("用户名已存在");
        }

        User user = new User();
        user.setUsername(normalizedUsername);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setNickname(nickname == null || nickname.isBlank() ? normalizedUsername : nickname.trim());
        user.setRole(User.Role.USER);
        userRepository.save(user);
        return toResult(user);
    }

    @Transactional
    public AuthResult login(String username, String password) {
        String normalizedUsername = username.trim();
        loginAttemptLimiter.checkAllowed(normalizedUsername);
        User user = userRepository.findByUsername(normalizedUsername).orElse(null);
        if (user == null || !user.isEnabled() || !passwordEncoder.matches(password, user.getPasswordHash())) {
            loginAttemptLimiter.recordFailure(normalizedUsername);
            throw BusinessException.badRequest("用户名或密码错误");
        }
        loginAttemptLimiter.recordSuccess(normalizedUsername);

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
        return toResult(user);
    }

    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> BusinessException.badRequest("用户不存在"));
        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw BusinessException.badRequest("原密码不正确");
        }
        if (oldPassword.equals(newPassword)) {
            throw BusinessException.badRequest("新密码不能与原密码相同");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setCredentialsVersion(user.getCredentialsVersion() + 1);
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public UserInfo currentUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> BusinessException.badRequest("用户不存在"));
        return new UserInfo(user.getId(), user.getUsername(), user.getNickname(), user.getRole().name());
    }

    private AuthResult toResult(User user) {
        return new AuthResult(
                jwtService.createToken(user),
                new UserInfo(user.getId(), user.getUsername(), user.getNickname(), user.getRole().name()));
    }

    public record AuthResult(String token, UserInfo user) {
    }

    public record UserInfo(Long id, String username, String nickname, String role) {
    }
}
