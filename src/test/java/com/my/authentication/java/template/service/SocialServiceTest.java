package com.my.authentication.java.template.service;

import com.my.authentication.java.template.dto.SocialLoginDTO;
import com.my.authentication.java.template.dto.SocialProvider;
import com.my.authentication.java.template.dto.SocialUserInfo;
import com.my.authentication.java.template.exception.RegraDeNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SocialServiceTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private RestClient restClient;

    @InjectMocks
    private SocialService socialService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(socialService, "googleClientId", "valid-client-id");
    }

    @Test
    void validateToken_Google_Success() {
        SocialLoginDTO dto = new SocialLoginDTO("valid-token", SocialProvider.GOOGLE);

        Map<String, Object> mockResponse = Map.of(
                "email", "user@google.com",
                "name", "Google User",
                "aud", "valid-client-id",
                "exp", String.valueOf(Instant.now().plusSeconds(3600).getEpochSecond())
        );

        when(restClient.get().uri(anyString()).retrieve().body(Map.class))
                .thenReturn(mockResponse);

        SocialUserInfo result = socialService.validateToken(dto);

        assertNotNull(result);
        assertEquals("user@google.com", result.email());
        assertEquals("Google User", result.name());
        assertEquals(SocialProvider.GOOGLE, result.provider());
    }

    @Test
    void validateToken_Google_InvalidClientId_ThrowsException() {
        SocialLoginDTO dto = new SocialLoginDTO("valid-token", SocialProvider.GOOGLE);

        Map<String, Object> mockResponse = Map.of(
                "email", "user@google.com",
                "aud", "invalid-client-id"
        );

        when(restClient.get().uri(anyString()).retrieve().body(Map.class))
                .thenReturn(mockResponse);

        assertThrows(RegraDeNegocioException.class, () -> socialService.validateToken(dto));
    }

    @Test
    void validateToken_Google_ExpiredToken_ThrowsException() {
        SocialLoginDTO dto = new SocialLoginDTO("expired-token", SocialProvider.GOOGLE);

        Map<String, Object> mockResponse = Map.of(
                "email", "user@google.com",
                "aud", "valid-client-id",
                "exp", String.valueOf(Instant.now().minusSeconds(3600).getEpochSecond())
        );

        when(restClient.get().uri(anyString()).retrieve().body(Map.class))
                .thenReturn(mockResponse);

        assertThrows(RegraDeNegocioException.class, () -> socialService.validateToken(dto));
    }

    @Test
    void validateToken_Microsoft_Success() {
        SocialLoginDTO dto = new SocialLoginDTO("valid-token", SocialProvider.MICROSOFT);

        Map<String, Object> mockResponse = Map.of(
                "mail", "user@microsoft.com",
                "displayName", "Microsoft User"
        );

        when(restClient.get().uri(anyString()).header(anyString(), anyString()).retrieve().body(Map.class))
                .thenReturn(mockResponse);

        SocialUserInfo result = socialService.validateToken(dto);

        assertNotNull(result);
        assertEquals("user@microsoft.com", result.email());
        assertEquals("Microsoft User", result.name());
        assertEquals(SocialProvider.MICROSOFT, result.provider());
    }

    @Test
    void validateToken_Microsoft_NoEmail_ThrowsException() {
        SocialLoginDTO dto = new SocialLoginDTO("valid-token", SocialProvider.MICROSOFT);

        Map<String, Object> mockResponse = Map.of(
                "displayName", "Microsoft User"
        );

        when(restClient.get().uri(anyString()).header(anyString(), anyString()).retrieve().body(Map.class))
                .thenReturn(mockResponse);

        assertThrows(RegraDeNegocioException.class, () -> socialService.validateToken(dto));
    }
}