package com.tableorder.auth.service;

import com.tableorder.auth.domain.Role;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class TokenServiceTest {

    private TokenService tokenService;
    private static final String SECRET = "testSecretKeyForUnitTestingPurposesOnlyMustBeLongEnough123456";
    private static final long EXPIRATION = 57600000L;

    @BeforeEach
    void setUp() {
        tokenService = new TokenService(SECRET, EXPIRATION);
    }

    @Test
    @DisplayName("관리자 토큰 생성 및 검증 성공")
    void generateAndValidateAdminToken() {
        String token = tokenService.generateAdminToken(1L, 1L, "admin", Role.OWNER);

        Claims claims = tokenService.validateToken(token);

        assertThat(claims.getSubject()).isEqualTo("1");
        assertThat(claims.get("storeId", Long.class)).isEqualTo(1L);
        assertThat(claims.get("role", String.class)).isEqualTo("OWNER");
        assertThat(claims.get("type", String.class)).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("테이블 토큰 생성 및 검증 성공")
    void generateAndValidateTableToken() {
        String token = tokenService.generateTableToken(1L, 5L, 3);

        Claims claims = tokenService.validateToken(token);

        assertThat(claims.getSubject()).isEqualTo("5");
        assertThat(claims.get("storeId", Long.class)).isEqualTo(1L);
        assertThat(claims.get("tableId", Long.class)).isEqualTo(5L);
        assertThat(claims.get("type", String.class)).isEqualTo("TABLE");
    }

    @Test
    @DisplayName("유효하지 않은 토큰 검증 시 false 반환")
    void isTokenValid_invalidToken() {
        assertThat(tokenService.isTokenValid("invalid-token")).isFalse();
    }

    @Test
    @DisplayName("유효한 토큰 검증 시 true 반환")
    void isTokenValid_validToken() {
        String token = tokenService.generateAdminToken(1L, 1L, "admin", Role.OWNER);
        assertThat(tokenService.isTokenValid(token)).isTrue();
    }
}
