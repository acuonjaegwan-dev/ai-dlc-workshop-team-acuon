package com.tableorder.auth.service;

import com.tableorder.auth.domain.AdminUser;
import com.tableorder.auth.domain.Role;
import com.tableorder.auth.dto.AdminLoginRequest;
import com.tableorder.auth.dto.AdminLoginResponse;
import com.tableorder.auth.exception.AccountLockedException;
import com.tableorder.auth.exception.AuthenticationFailedException;
import com.tableorder.auth.repository.AdminUserRepository;
import com.tableorder.auth.repository.TableCredentialRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @InjectMocks
    private AuthService authService;

    @Mock
    private AdminUserRepository adminUserRepository;

    @Mock
    private TableCredentialRepository tableCredentialRepository;

    @Mock
    private TokenService tokenService;

    @Mock
    private LoginAttemptService loginAttemptService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("관리자 로그인 성공 시 JWT 토큰을 반환한다")
    void authenticateAdmin_success() {
        AdminLoginRequest request = AdminLoginRequest.builder()
                .storeId(1L).username("admin").password("password123").build();

        AdminUser user = AdminUser.builder()
                .id(1L).storeId(1L).username("admin")
                .password("encoded").role(Role.OWNER).isActive(true).build();

        given(loginAttemptService.isAccountLocked(1L, "admin")).willReturn(false);
        given(adminUserRepository.findByStoreIdAndUsernameAndIsActiveTrue(1L, "admin"))
                .willReturn(Optional.of(user));
        given(passwordEncoder.matches("password123", "encoded")).willReturn(true);
        given(tokenService.generateAdminToken(1L, 1L, "admin", Role.OWNER)).willReturn("jwt-token");
        given(tokenService.getExpirationMs()).willReturn(57600000L);

        AdminLoginResponse response = authService.authenticateAdmin(request, "127.0.0.1");

        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getRole()).isEqualTo("OWNER");
        then(loginAttemptService).should().resetFailedAttempts(1L, "admin");
    }

    @Test
    @DisplayName("잘못된 비밀번호로 로그인 시 AuthenticationFailedException 발생")
    void authenticateAdmin_wrongPassword() {
        AdminLoginRequest request = AdminLoginRequest.builder()
                .storeId(1L).username("admin").password("wrong").build();

        AdminUser user = AdminUser.builder()
                .id(1L).storeId(1L).username("admin")
                .password("encoded").role(Role.OWNER).isActive(true).build();

        given(loginAttemptService.isAccountLocked(1L, "admin")).willReturn(false);
        given(adminUserRepository.findByStoreIdAndUsernameAndIsActiveTrue(1L, "admin"))
                .willReturn(Optional.of(user));
        given(passwordEncoder.matches("wrong", "encoded")).willReturn(false);

        assertThatThrownBy(() -> authService.authenticateAdmin(request, "127.0.0.1"))
                .isInstanceOf(AuthenticationFailedException.class);

        then(loginAttemptService).should().recordFailedAttempt(1L, "admin", "127.0.0.1");
    }

    @Test
    @DisplayName("계정 잠금 시 AccountLockedException 발생")
    void authenticateAdmin_accountLocked() {
        AdminLoginRequest request = AdminLoginRequest.builder()
                .storeId(1L).username("admin").password("password").build();

        given(loginAttemptService.isAccountLocked(1L, "admin")).willReturn(true);

        assertThatThrownBy(() -> authService.authenticateAdmin(request, "127.0.0.1"))
                .isInstanceOf(AccountLockedException.class);
    }
}
