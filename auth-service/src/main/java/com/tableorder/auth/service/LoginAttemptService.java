package com.tableorder.auth.service;

import com.tableorder.auth.domain.LoginAttempt;
import com.tableorder.auth.repository.LoginAttemptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class LoginAttemptService {

    private final LoginAttemptRepository loginAttemptRepository;

    @Value("${auth.login-attempt.max-attempts}")
    private int maxAttempts;

    @Value("${auth.login-attempt.lock-duration-minutes}")
    private int lockDurationMinutes;

    public boolean isAccountLocked(Long storeId, String username) {
        LocalDateTime lockThreshold = LocalDateTime.now().minusMinutes(lockDurationMinutes);
        long failedAttempts = loginAttemptRepository
                .countByStoreIdAndUsernameAndSuccessFalseAndAttemptedAtAfter(
                        storeId, username, lockThreshold);
        return failedAttempts >= maxAttempts;
    }

    @Transactional
    public void recordFailedAttempt(Long storeId, String username, String ipAddress) {
        LoginAttempt attempt = LoginAttempt.builder()
                .storeId(storeId)
                .username(username)
                .success(false)
                .ipAddress(ipAddress)
                .build();
        loginAttemptRepository.save(attempt);
    }

    @Transactional
    public void recordSuccessfulLogin(Long storeId, String username, String ipAddress) {
        LoginAttempt attempt = LoginAttempt.builder()
                .storeId(storeId)
                .username(username)
                .success(true)
                .ipAddress(ipAddress)
                .build();
        loginAttemptRepository.save(attempt);
    }

    @Transactional
    public void resetFailedAttempts(Long storeId, String username) {
        loginAttemptRepository.deleteByStoreIdAndUsername(storeId, username);
    }
}
