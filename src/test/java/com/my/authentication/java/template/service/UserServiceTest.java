package com.my.authentication.java.template.service;

import com.my.authentication.java.template.dto.ChangePasswordDTO;
import com.my.authentication.java.template.dto.UserUpdateDTO;
import com.my.authentication.java.template.entity.User;
import com.my.authentication.java.template.exception.RegraDeNegocioException;
import com.my.authentication.java.template.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("test@test.com");
        user.setName("Test User");
        user.setEnabled(true);
        user.setPasswordHash("hashedPassword");
        user.setPasswordHistory(new ArrayList<>());
    }

    @Test
    void banUser_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.banUser(1L);

        assertFalse(user.isEnabled());
        verify(userRepository).save(user);
    }

    @Test
    void deleteUser_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.deleteUser(1L);

        verify(userRepository).delete(user);
    }

    @Test
    void changePassword_Success() {
        ChangePasswordDTO dto = new ChangePasswordDTO("oldPass", "newPass");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass", "hashedPassword")).thenReturn(true);
        when(passwordEncoder.encode("newPass")).thenReturn("newHashedPass");

        userService.changePassword("test@test.com", dto);

        assertEquals("newHashedPass", user.getPasswordHash());
        verify(userRepository).save(user);
    }

    @Test
    void changePassword_WrongCurrentPassword_ThrowsException() {
        ChangePasswordDTO dto = new ChangePasswordDTO("wrongOld", "newPass");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongOld", "hashedPassword")).thenReturn(false);

        assertThrows(RegraDeNegocioException.class, () -> userService.changePassword("test@test.com", dto));
        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_PasswordReuse_ThrowsException() {
        user.addToPasswordHistory("oldHashedPass");
        ChangePasswordDTO dto = new ChangePasswordDTO("oldPass", "newPass");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass", "hashedPassword")).thenReturn(true);
        when(passwordEncoder.matches("newPass", "oldHashedPass")).thenReturn(true);

        assertThrows(RegraDeNegocioException.class, () -> userService.changePassword("test@test.com", dto));
    }

    @Test
    void updateProfile_Success() {
        UserUpdateDTO dto = new UserUpdateDTO("New Name", "new@test.com");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("new@test.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(user);

        User updatedUser = userService.updateProfile("test@test.com", dto);

        assertEquals("New Name", updatedUser.getName());
        assertEquals("new@test.com", updatedUser.getEmail());
        verify(userRepository).save(user);
    }

    @Test
    void updateProfile_EmailAlreadyInUse_ThrowsException() {
        UserUpdateDTO dto = new UserUpdateDTO("New Name", "inuse@test.com");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("inuse@test.com")).thenReturn(true);

        assertThrows(RegraDeNegocioException.class, () -> userService.updateProfile("test@test.com", dto));
        verify(userRepository, never()).save(any());
    }

    @Test
    void findUserByIdOrThrow_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RegraDeNegocioException.class, () -> userService.findUserByIdOrThrow(1L));
    }

    @Test
    void findUserByEmailOrThrow_ThrowsException() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        assertThrows(RegraDeNegocioException.class, () -> userService.findUserByEmailOrThrow("test@test.com"));
    }

    @Test
    void getUserIdByEmail_Success() {
        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(user));
        Long id = userService.getUserIdByEmail("test@test.com");
        assertEquals(1L, id);
    }
}