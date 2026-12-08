package com.iam.platform.service;

import com.iam.platform.Role;
import com.iam.platform.dto.*;
import com.iam.platform.entity.RoleEntity;
import com.iam.platform.entity.User;
import com.iam.platform.entity.UserRole;
import com.iam.platform.repository.RoleRepository;
import com.iam.platform.repository.UserRepository;
import com.iam.platform.repository.UserRoleRepository;
import com.iam.platform.security.JwtService;
import com.iam.platform.security.PasswordService;
import com.iam.platform.security.RefreshTokenService;
import com.iam.platform.security.TotpService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordService passwordService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final TotpService totpService;
    private final AccountLockService accountLockService;
    private final AuditService auditService;

    public AuthServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            PasswordService passwordService,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            TotpService totpService,
            AccountLockService accountLockService,
            AuditService auditService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordService = passwordService;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.totpService = totpService;
        this.accountLockService = accountLockService;
        this.auditService = auditService;
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername().trim());
        user.setEmail(request.getEmail().trim());
        user.setPasswordHash(passwordService.hashPassword(request.getPassword()));
        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setStatus("ACTIVE");
        user.setMfaEnabled(false);
        user = userRepository.save(user);

        RoleEntity studentRole = roleRepository.findByName(Role.ROLE_STUDENT)
                .orElseGet(() -> roleRepository.save(
                        new RoleEntity(Role.ROLE_STUDENT, "Студент")));
        userRoleRepository.save(new UserRole(user.getId(), studentRole.getId()));

        auditService.logAction(user.getUsername(), "REGISTER", "USER",
                user.getId().toString(), "User registered", null);

        List<String> roles = getRoleNames(user);
        String refreshToken = refreshTokenService.createRefreshToken(user.getUsername());
        return new AuthResponse(
                "User registered successfully",
                jwtService.generateToken(user.getUsername(), roles),
                refreshToken,
                "Bearer",
                false);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        if (accountLockService.isLocked(request.getUsername())) {
            throw new IllegalArgumentException("Account is temporarily locked");
        }

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new IllegalArgumentException("Account is not active");
        }
        if (!passwordService.verifyPassword(request.getPassword(), user.getPasswordHash())) {
            accountLockService.recordFailure(request.getUsername(), null);
            auditService.logAction(request.getUsername(), "LOGIN_FAILED", "USER",
                    user.getId().toString(), "Invalid password", null);
            throw new IllegalArgumentException("Invalid username or password");
        }

        accountLockService.recordSuccess(request.getUsername(), null);
        auditService.logAction(request.getUsername(), "LOGIN", "USER",
                user.getId().toString(), "Password verified", null);

        if (Boolean.TRUE.equals(user.getMfaEnabled())) {
            return new AuthResponse(
                    "MFA verification required", null, null, "Bearer", true);
        }

        return issueTokens(user);
    }

    @Override
    public AuthResponse verifyMfa(MfaVerifyRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Invalid MFA user"));

        if (user.getMfaSecret() == null || user.getMfaSecret().isBlank()) {
            throw new IllegalArgumentException("MFA is not configured");
        }

        int code;
        try {
            code = Integer.parseInt(request.getCode());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("MFA code must contain digits");
        }

        if (!totpService.verifyCode(user.getMfaSecret(), code)) {
            throw new IllegalArgumentException("Invalid MFA code");
        }

        user.setMfaEnabled(true);
        auditService.logAction(user.getUsername(), "MFA_VERIFIED", "USER",
                user.getId().toString(), "MFA verification succeeded", null);
        return issueTokens(user);
    }

    @Override
    public AuthResponse refresh(RefreshTokenRequest request) {
        if (!refreshTokenService.isRefreshTokenValid(request.getRefreshToken())) {
            throw new IllegalArgumentException("Refresh token is invalid");
        }

        String username = refreshTokenService.getUsername(request.getRefreshToken());
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        refreshTokenService.revokeRefreshToken(request.getRefreshToken());
        return issueTokens(user);
    }

    @Override
    public void logout(RefreshTokenRequest request) {
        refreshTokenService.revokeRefreshToken(request.getRefreshToken());
    }

    @Override
    public MfaSetupResponse setupMfa(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String secret = totpService.generateSecret();
        user.setMfaSecret(secret);
        user.setMfaEnabled(false);
        return new MfaSetupResponse(
                secret,
                totpService.generateOtpAuthUri(username, secret));
    }

    private AuthResponse issueTokens(User user) {
        List<String> roles = getRoleNames(user);
        String refreshToken = refreshTokenService.createRefreshToken(user.getUsername());
        return new AuthResponse(
                "Authentication successful",
                jwtService.generateToken(user.getUsername(), roles),
                refreshToken,
                "Bearer",
                false);
    }

    private List<String> getRoleNames(User user) {
        return userRoleRepository.findByUserId(user.getId()).stream()
                .map(UserRole::getRoleId)
                .map(roleRepository::findById)
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .map(RoleEntity::getName)
                .map(Role::name)
                .distinct()
                .toList();
    }
}
