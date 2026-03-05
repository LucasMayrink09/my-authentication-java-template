package com.my.authentication.java.template.service;

import com.my.authentication.java.template.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JwtServiceTest {

    private JwtService jwtService;
    private final String validSecret = "12345678901234567890123456789012";
    private final long expiration = 3600000;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(validSecret, expiration);
    }

    @Test
    void constructorThrowsExceptionForShortSecret() {
        assertThrows(IllegalStateException.class, () -> new JwtService("short-secret", expiration));
    }

    @Test
    void generateAndExtractTokenDataSuccessfully() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(100L);
        when(user.getEmail()).thenReturn("test@example.com");

        doReturn(List.of("USER")).when(user).getRoles();

        when(user.getLastPasswordChange()).thenReturn(Instant.ofEpochMilli(1680000000000L));

        String token = jwtService.generateToken(user);

        assertNotNull(token);
        assertEquals(100L, jwtService.extractUserId(token));
        assertEquals(1680000000000L, jwtService.extractPwdChange(token));
    }

    @Test
    void generateTokenWithNullLastPasswordChange() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(200L);
        when(user.getEmail()).thenReturn("test2@example.com");

        doReturn(List.of("ADMIN")).when(user).getRoles();

        when(user.getLastPasswordChange()).thenReturn(null);

        String token = jwtService.generateToken(user);

        assertNotNull(token);
        assertEquals(200L, jwtService.extractUserId(token));
        assertEquals(0L, jwtService.extractPwdChange(token));
    }

    @Test
    void extractUserIdThrowsExceptionForInvalidToken() {
        assertThrows(BadCredentialsException.class, () -> jwtService.extractUserId("invalid.token.here"));
    }
}