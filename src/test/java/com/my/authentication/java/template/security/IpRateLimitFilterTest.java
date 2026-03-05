package com.my.authentication.java.template.security;

import com.my.authentication.java.template.service.RateLimitService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IpRateLimitFilterTest {

    @Mock
    private RateLimitService rateLimitService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private IpRateLimitFilter ipRateLimitFilter;

    @Test
    void shouldConsumeRateLimitForProtectedPath() throws ServletException, IOException {
        when(request.getRequestURI()).thenReturn("/api/auth/login");
        when(request.getHeader("X-Forwarded-For")).thenReturn(null);
        when(request.getRemoteAddr()).thenReturn("192.168.1.50");

        ipRateLimitFilter.doFilterInternal(request, response, filterChain);

        verify(rateLimitService).consume("ip:192.168.1.50", 10, 60);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldExtractIpFromXForwardedForHeader() throws ServletException, IOException {
        when(request.getRequestURI()).thenReturn("/api/auth/register");
        when(request.getHeader("X-Forwarded-For")).thenReturn("10.0.0.5, 192.168.1.1");

        ipRateLimitFilter.doFilterInternal(request, response, filterChain);

        verify(rateLimitService).consume("ip:10.0.0.5", 10, 60);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldNotConsumeRateLimitForUnprotectedPath() throws ServletException, IOException {
        when(request.getRequestURI()).thenReturn("/api/users/profile");

        ipRateLimitFilter.doFilterInternal(request, response, filterChain);

        verifyNoInteractions(rateLimitService);
        verify(filterChain).doFilter(request, response);
    }
}