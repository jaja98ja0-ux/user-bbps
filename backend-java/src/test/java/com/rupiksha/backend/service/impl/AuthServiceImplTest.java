package com.rupiksha.backend.service.impl;

import com.rupiksha.backend.api.dto.AuthDtos;
import com.rupiksha.backend.config.AppProperties;
import com.rupiksha.backend.domain.*;
import com.rupiksha.backend.repository.RefreshTokenRepository;
import com.rupiksha.backend.repository.RoleRepository;
import com.rupiksha.backend.repository.UserRepository;
import com.rupiksha.backend.repository.UserServiceRepository;
import com.rupiksha.backend.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private UserServiceRepository userServiceRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private AppProperties appProperties;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(
                userRepository,
                roleRepository,
                refreshTokenRepository,
                userServiceRepository,
                passwordEncoder,
                jwtService,
                appProperties
        );
    }

    @Test
    void login_validRetailerUser_issuesTokens() {
        Role role = new Role();
        role.setName(RoleName.RETAILER);

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("9876543210");
        user.setMobile("9876543210");
        user.setPasswordHash("encodedSecret");
        user.setStatus(UserStatus.ACTIVE);
        user.setRoles(Set.of(role));

        when(userRepository.findByUsername("9876543210")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Secret@123", "encodedSecret")).thenReturn(true);
        when(appProperties.jwt()).thenReturn(new AppProperties.Jwt("rupiksha", "secret-secret-secret-secret-32chars", 480, 15));
        when(jwtService.createAccessToken(eq(user.getId()), eq("9876543210"), anyList())).thenReturn("jwt-access-token");

        AuthDtos.AuthResponse response = authService.login(new AuthDtos.LoginRequest("9876543210", "Secret@123", null));

        assertThat(response.accessToken()).isEqualTo("jwt-access-token");
        assertThat(response.user().mobile()).isEqualTo("9876543210");
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    void login_wrongPassword_throwsInvalidCredentials() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("9876543210");
        user.setPasswordHash("encodedSecret");
        user.setStatus(UserStatus.ACTIVE);

        when(userRepository.findByUsername("9876543210")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("WrongPass", "encodedSecret")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new AuthDtos.LoginRequest("9876543210", "WrongPass", null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid credentials");
    }

    @Test
    void logout_revokesExistingRefreshToken() {
        RefreshToken rt = new RefreshToken();
        rt.setRevoked(false);
        when(refreshTokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(rt));

        authService.logout("raw-refresh-token");

        assertThat(rt.isRevoked()).isTrue();
        verify(refreshTokenRepository).save(rt);
    }
}
