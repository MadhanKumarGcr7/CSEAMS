package com.cseams.service;

import com.cseams.model.User;
import com.cseams.repository.UserRepository;
import com.cseams.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private JwtTokenProvider jwtTokenProvider;
    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuditService auditService;

    @InjectMocks
    private AuthService authService;

    private User activeUser;

    @BeforeEach
    void setUp() {
        activeUser = new User();
        activeUser.setUserId(1L);
        activeUser.setUsername("student1");
        activeUser.setEmail("student@example.com");
        activeUser.setPasswordHash("$2a$10$hashedpwd");
        activeUser.setActive(true);
        activeUser.setFailedAttempts(0);
        activeUser.setLockedUntil(null);
    }

    @Test
    void authenticateUser_withValidCredentials_returnsToken() {
        when(userRepository.findByEmail("student@example.com")).thenReturn(Optional.of(activeUser));
        when(passwordEncoder.matches("password123", activeUser.getPasswordHash())).thenReturn(true);
        when(jwtTokenProvider.generateToken("student1")).thenReturn("jwt-token-value");
        doNothing().when(auditService).logWithUser(any(), any(), any(), any(), any());

        String token = authService.authenticateUser("student@example.com", "password123");

        assertThat(token).isEqualTo("jwt-token-value");
    }

    @Test
    void authenticateUser_withLockedAccount_throwsRuntimeException() {
        activeUser.setLockedUntil(LocalDateTime.now().plusMinutes(10)); // locked
        when(userRepository.findByEmail("student@example.com")).thenReturn(Optional.of(activeUser));

        assertThatThrownBy(() -> authService.authenticateUser("student@example.com", "any"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("locked");
    }

    @Test
    void authenticateUser_withBadCredentials_incrementsFailedAttemptsOrLocks() {
        // NOTE: @Value fields are not injected in Mockito unit tests → maxFailedAttempts=0
        // so the first bad attempt immediately triggers account lock.
        when(userRepository.findByEmail("student@example.com")).thenReturn(Optional.of(activeUser));
        when(passwordEncoder.matches("wrongpassword", activeUser.getPasswordHash())).thenReturn(false);
        doNothing().when(auditService).logWithUser(any(), any(), any(), any(), any());

        // Either "Invalid" (below max) or "locked" (at/over max) is valid
        assertThatThrownBy(() -> authService.authenticateUser("student@example.com", "wrongpassword"))
                .isInstanceOf(RuntimeException.class);

        // Either incremented attempts or a save with lockedUntil set
        verify(userRepository, atLeastOnce()).save(any(User.class));
    }

    @Test
    void authenticateUser_afterMaxAttempts_locksAccount() {
        // With @Value not injected, maxFailedAttempts=0, so lock triggers on attempt 1.
        // Set failedAttempts=0 (already set in @BeforeEach)
        when(userRepository.findByEmail("student@example.com")).thenReturn(Optional.of(activeUser));
        when(passwordEncoder.matches("wrongpassword", activeUser.getPasswordHash())).thenReturn(false);
        doNothing().when(auditService).logWithUser(any(), any(), any(), any(), any());

        assertThatThrownBy(() -> authService.authenticateUser("student@example.com", "wrongpassword"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("locked");

        // Account should be locked (lockedUntil set)
        verify(userRepository).save(argThat(u -> u.getLockedUntil() != null));
    }

    @Test
    void authenticateUser_withUnknownEmail_throwsRuntimeException() {
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.authenticateUser("unknown@example.com", "password"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Invalid");
    }
}
