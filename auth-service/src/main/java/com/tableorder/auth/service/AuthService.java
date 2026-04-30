package com.tableorder.auth.service;

import com.tableorder.auth.domain.AdminUser;
import com.tableorder.auth.domain.TableCredential;
import com.tableorder.auth.dto.*;
import com.tableorder.auth.exception.AccountLockedException;
import com.tableorder.auth.exception.AuthenticationFailedException;
import com.tableorder.auth.repository.AdminUserRepository;
import com.tableorder.auth.repository.TableCredentialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AdminUserRepository adminUserRepository;
    private final TableCredentialRepository tableCredentialRepository;
    private final TokenService tokenService;
    private final LoginAttemptService loginAttemptService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AdminLoginResponse authenticateAdmin(AdminLoginRequest request, String ipAddress) {
        if (loginAttemptService.isAccountLocked(request.getStoreId(), request.getUsername())) {
            log.warn("Account locked: storeId={}, username={}", request.getStoreId(), request.getUsername());
            throw new AccountLockedException("Account is locked due to too many failed attempts. Try again later.");
        }

        AdminUser user = adminUserRepository
                .findByStoreIdAndUsernameAndIsActiveTrue(request.getStoreId(), request.getUsername())
                .orElseThrow(() -> {
                    loginAttemptService.recordFailedAttempt(request.getStoreId(), request.getUsername(), ipAddress);
                    return new AuthenticationFailedException("Invalid credentials");
                });

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            loginAttemptService.recordFailedAttempt(request.getStoreId(), request.getUsername(), ipAddress);
            log.warn("Failed login attempt: storeId={}, username={}", request.getStoreId(), request.getUsername());
            throw new AuthenticationFailedException("Invalid credentials");
        }

        loginAttemptService.recordSuccessfulLogin(request.getStoreId(), request.getUsername(), ipAddress);
        loginAttemptService.resetFailedAttempts(request.getStoreId(), request.getUsername());

        String token = tokenService.generateAdminToken(
                user.getId(), user.getStoreId(), user.getUsername(), user.getRole());

        log.info("Admin login successful: storeId={}, username={}, role={}",
                request.getStoreId(), request.getUsername(), user.getRole());

        return AdminLoginResponse.builder()
                .token(token)
                .expiresIn(tokenService.getExpirationMs())
                .role(user.getRole().name())
                .username(user.getUsername())
                .storeId(user.getStoreId())
                .build();
    }

    @Transactional(readOnly = true)
    public TableLoginResponse authenticateTable(TableLoginRequest request) {
        TableCredential credential = tableCredentialRepository
                .findByStoreIdAndTableId(request.getStoreId(), request.getTableId())
                .orElseThrow(() -> new AuthenticationFailedException("Invalid table credentials"));

        if (!passwordEncoder.matches(request.getPassword(), credential.getPassword())) {
            throw new AuthenticationFailedException("Invalid table credentials");
        }

        String token = tokenService.generateTableToken(
                request.getStoreId(), request.getTableId(), request.getTableNumber());

        log.info("Table login successful: storeId={}, tableId={}", request.getStoreId(), request.getTableId());

        return TableLoginResponse.builder()
                .token(token)
                .expiresIn(tokenService.getExpirationMs())
                .tableId(request.getTableId())
                .tableNumber(request.getTableNumber())
                .build();
    }

    public TokenValidationResponse validateToken(String token) {
        try {
            var claims = tokenService.validateToken(token);
            return TokenValidationResponse.builder()
                    .valid(true)
                    .userId(claims.getSubject())
                    .storeId(claims.get("storeId", Long.class))
                    .role(claims.get("role", String.class))
                    .type(claims.get("type", String.class))
                    .build();
        } catch (Exception e) {
            return TokenValidationResponse.builder()
                    .valid(false)
                    .build();
        }
    }
}
