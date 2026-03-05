package com.my.authentication.java.template.service;

import com.my.authentication.java.template.dto.*;
import com.my.authentication.java.template.entity.User;
import com.my.authentication.java.template.exception.RegraDeNegocioException;
import com.my.authentication.java.template.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private RateLimitService rateLimitService;
    @Mock
    private UserService userService;
    @Mock
    private SocialService socialService;

    @InjectMocks
    private AuthService authService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setEmail("test@test.com");
        user.setPasswordHash("hashedPassword");
        user.setEnabled(true);
        user.setEmailVerified(true);
        user.setAuthProvider(User.AuthProvider.LOCAL);
    }

    @Test
    void login_Success() {
        LoginDTO loginDTO = new LoginDTO("test@test.com", "password");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "hashedPassword")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("jwt-token");

        LoginResponseDTO response = authService.login(loginDTO);

        assertNotNull(response);
        assertEquals("jwt-token", response.token());
        verify(userRepository).save(user);
    }

    @Test
    void login_InvalidPassword_ThrowsException() {
        LoginDTO loginDTO = new LoginDTO("test@test.com", "wrong");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashedPassword")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> authService.login(loginDTO));
        verify(userRepository).save(user);
    }

    @Test
    void register_Success() {
        UserRegistrationDTO dto = new UserRegistrationDTO("Test Name", "new@test.com", "password");

        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");

        String token = authService.register(dto);

        assertNotNull(token);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_EmailAlreadyExists_ThrowsException() {
        UserRegistrationDTO dto = new UserRegistrationDTO("Test Name", "test@test.com", "password");

        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        assertThrows(RegraDeNegocioException.class, () -> authService.register(dto));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void forgotPassword_Success() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(anyString())).thenReturn("hashedToken");

        String code = authService.forgotPassword("test@test.com");

        assertNotNull(code);
        assertEquals(6, code.length());
        verify(userRepository).save(user);
    }
}