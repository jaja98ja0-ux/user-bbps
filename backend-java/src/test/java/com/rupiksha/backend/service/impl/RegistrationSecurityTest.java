package com.rupiksha.backend.service.impl;

import com.rupiksha.backend.api.dto.AuthDtos;
import com.rupiksha.backend.config.AppProperties;
import com.rupiksha.backend.domain.*;
import com.rupiksha.backend.repository.*;
import com.rupiksha.backend.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrationSecurityTest {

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
    @Mock
    private RegistrationRateLimiter registrationRateLimiter;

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
                appProperties,
                registrationRateLimiter
        );
    }

    @Test
    @DisplayName("Direct registration with name, mobile, and password succeeds without OTP or documents and enables BBPS")
    void register_withNameMobileAndPassword_createsActiveUserWithBbpsEnabled() {
        AuthDtos.RegisterRequest req = new AuthDtos.RegisterRequest(
                null, "9876543210", null, "Rahul Kumar", "Secret@123", "RETAILER"
        );

        Role retailerRole = new Role();
        retailerRole.setName(RoleName.RETAILER);
        when(roleRepository.findByName(RoleName.RETAILER)).thenReturn(Optional.of(retailerRole));
        when(userRepository.findByMobileAndRole("9876543210", RoleName.RETAILER)).thenReturn(Optional.empty());
        when(userRepository.findByMobile("9876543210")).thenReturn(Optional.empty());
        when(userRepository.findByEmailAndRole("9876543210@user.rupiksha.local", RoleName.RETAILER)).thenReturn(Optional.empty());
        when(userRepository.findByEmail("9876543210@user.rupiksha.local")).thenReturn(Optional.empty());
        when(userRepository.findByUsername("9876543210")).thenReturn(Optional.empty());
        when(passwordEncoder.encode(any())).thenReturn("hashedSecret");

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(UUID.randomUUID());
            return u;
        });

        AuthDtos.UserView view = authService.register(req, "192.168.1.50");

        assertThat(view).isNotNull();
        assertThat(view.fullName()).isEqualTo("Rahul Kumar");
        assertThat(view.mobile()).isEqualTo("9876543210");
        assertThat(view.username()).isEqualTo("9876543210");
        assertThat(view.status()).isEqualTo(UserStatus.ACTIVE.name());
        verify(registrationRateLimiter).checkAndIncrement("192.168.1.50", "9876543210");
        verify(userRepository).save(any(User.class));
        verify(userServiceRepository, atLeastOnce()).save(argThat(us ->
                us.getServiceType() == ServiceType.BBPS && Boolean.TRUE.equals(us.getIsEnabled())));
    }

    @Test
    @DisplayName("Registration falls back to default display name if fullName is omitted")
    void register_withoutFullName_usesFallbackName() {
        AuthDtos.RegisterRequest req = new AuthDtos.RegisterRequest(
                null, "9876543210", null, null, "Secret@123", "RETAILER"
        );

        Role retailerRole = new Role();
        retailerRole.setName(RoleName.RETAILER);
        when(roleRepository.findByName(RoleName.RETAILER)).thenReturn(Optional.of(retailerRole));
        when(userRepository.findByMobileAndRole("9876543210", RoleName.RETAILER)).thenReturn(Optional.empty());
        when(userRepository.findByMobile("9876543210")).thenReturn(Optional.empty());
        when(userRepository.findByEmailAndRole("9876543210@user.rupiksha.local", RoleName.RETAILER)).thenReturn(Optional.empty());
        when(userRepository.findByEmail("9876543210@user.rupiksha.local")).thenReturn(Optional.empty());
        when(userRepository.findByUsername("9876543210")).thenReturn(Optional.empty());
        when(passwordEncoder.encode(any())).thenReturn("hashedSecret");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(UUID.randomUUID());
            return u;
        });

        AuthDtos.UserView view = authService.register(req, "192.168.1.50");
        assertThat(view.fullName()).isEqualTo("User 3210");
    }

    @Test
    @DisplayName("Registration fails when mobile number has fewer than 10 digits")
    void register_invalidMobile_throwsException() {
        AuthDtos.RegisterRequest req = new AuthDtos.RegisterRequest(
                "12345", "12345", null, "Test User", "Secret@123", "RETAILER"
        );

        assertThatThrownBy(() -> authService.register(req, "192.168.1.50"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("valid 10-digit mobile number");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Registration fails when mobile number is already registered")
    void register_duplicateMobile_throwsException() {
        AuthDtos.RegisterRequest req = new AuthDtos.RegisterRequest(
                "9876543210", "9876543210", null, "Rahul Kumar", "Secret@123", "RETAILER"
        );

        Role role = new Role();
        role.setName(RoleName.RETAILER);
        when(roleRepository.findByName(RoleName.RETAILER)).thenReturn(Optional.of(role));
        when(userRepository.findByMobileAndRole("9876543210", RoleName.RETAILER)).thenReturn(Optional.of(new User()));

        assertThatThrownBy(() -> authService.register(req, "192.168.1.50"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Mobile number already registered");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Self-registration as ADMIN is strictly blocked (Privilege Escalation Prevention)")
    void register_adminRole_blocked() {
        AuthDtos.RegisterRequest req = new AuthDtos.RegisterRequest(
                "9876543210", "9876543210", null, "Admin Test", "Secret@123", "ADMIN"
        );

        assertThatThrownBy(() -> authService.register(req, "192.168.1.50"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Admin accounts cannot be self-registered");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Self-registration as SUPER_ADMIN or DEVELOPER is strictly blocked")
    void register_superAdminRole_blocked() {
        AuthDtos.RegisterRequest req = new AuthDtos.RegisterRequest(
                "9876543210", "9876543210", null, "Super Admin Test", "Secret@123", "SUPER_ADMIN"
        );

        assertThatThrownBy(() -> authService.register(req, "192.168.1.50"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Admin accounts cannot be self-registered");

        verify(userRepository, never()).save(any());
    }
}
