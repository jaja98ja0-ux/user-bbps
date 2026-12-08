package com.rupiksha.backend.service.impl;

import com.rupiksha.backend.api.dto.AuthDtos;
import com.rupiksha.backend.config.AppProperties;
import com.rupiksha.backend.domain.*;
import com.rupiksha.backend.repository.*;
import com.rupiksha.backend.security.JwtService;
import com.rupiksha.backend.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserServiceRepository userServiceRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AppProperties appProperties;
    private final RegistrationRateLimiter registrationRateLimiter;

    public AuthServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            RefreshTokenRepository refreshTokenRepository,
            UserServiceRepository userServiceRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AppProperties appProperties
    ) {
        this(userRepository, roleRepository, refreshTokenRepository,
                userServiceRepository, passwordEncoder, jwtService, appProperties,
                new RegistrationRateLimiter());
    }

    @Autowired
    public AuthServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            RefreshTokenRepository refreshTokenRepository,
            UserServiceRepository userServiceRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AppProperties appProperties,
            @Autowired(required = false) RegistrationRateLimiter registrationRateLimiter
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.userServiceRepository = userServiceRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.appProperties = appProperties;
        this.registrationRateLimiter = registrationRateLimiter != null ? registrationRateLimiter : new RegistrationRateLimiter();
    }

    @Override
    @Transactional
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        String identifier = request.username() == null ? "" : request.username().trim();

        User user;
        if (request.role() != null && !request.role().isBlank()) {
            RoleName roleName = resolveRoleForLogin(request.role());
            user = userRepository.findByUsernameAndRole(identifier, roleName)
                    .or(() -> userRepository.findByMobileAndRole(identifier, roleName))
                    .or(() -> userRepository.findByEmailAndRole(identifier, roleName))
                    .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        } else {
            user = userRepository.findByUsername(identifier)
                    .or(() -> userRepository.findByMobile(identifier))
                    .or(() -> userRepository.findByEmail(identifier))
                    .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        if (user.getStatus() != UserStatus.APPROVED && user.getStatus() != UserStatus.ACTIVE) {
            throw new IllegalArgumentException("Account is not active or approved");
        }

        boolean isAdmin = user.getRoles().stream()
                .anyMatch(r -> r.getName() == RoleName.ADMIN);
        if (isAdmin) {
            log.warn("Blocked direct login attempt for ADMIN user: {}", user.getUsername());
            throw new IllegalArgumentException("Invalid credentials");
        }

        return issueTokens(user);
    }

    @Override
    @Transactional
    public AuthDtos.AuthResponse refresh(AuthDtos.RefreshRequest request) {
        String hash = sha256(request.refreshToken());
        RefreshToken rt = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));
        if (rt.isRevoked() || rt.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Refresh token expired/revoked");
        }
        rt.setRevoked(true);
        refreshTokenRepository.save(rt);
        return issueTokens(rt.getUser());
    }

    @Override
    @Transactional
    public AuthDtos.UserView register(AuthDtos.RegisterRequest request) {
        return register(request, "unknown");
    }

    @Override
    @Transactional
    public AuthDtos.UserView register(AuthDtos.RegisterRequest request, String clientIp) {
        String rawMobile = request.mobile() == null ? "" : request.mobile().trim();
        String digitsOnly = rawMobile.replaceAll("\\D", "");
        String cleanMobile = digitsOnly.length() > 10 ? digitsOnly.substring(digitsOnly.length() - 10) : digitsOnly;
        if (cleanMobile.length() < 10) {
            throw new IllegalArgumentException("Please enter a valid 10-digit mobile number");
        }

        if (registrationRateLimiter != null) {
            registrationRateLimiter.checkAndIncrement(clientIp, cleanMobile);
        }

        RoleName roleName = resolveSelfRegistrationRole(request.role());
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalArgumentException("Role seed missing: " + roleName));

        if (userRepository.findByMobileAndRole(cleanMobile, roleName).isPresent()
                || userRepository.findByMobile(cleanMobile).isPresent()) {
            throw new IllegalArgumentException("Mobile number already registered");
        }

        String resolvedEmail = isPresent(request.email())
                ? request.email().trim()
                : (cleanMobile + "@user.rupiksha.local");
        if (userRepository.findByEmailAndRole(resolvedEmail, roleName).isPresent()
                || userRepository.findByEmail(resolvedEmail).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }

        String targetUsername = isPresent(request.username()) ? request.username().trim() : cleanMobile;
        if (userRepository.findByUsername(targetUsername).isPresent()) {
            targetUsername = targetUsername + "_" + roleName.name();
            if (userRepository.findByUsername(targetUsername).isPresent()) {
                throw new IllegalArgumentException("Username already exists");
            }
        }

        String resolvedFullName = isPresent(request.fullName())
                ? request.fullName().trim()
                : ("User " + cleanMobile.substring(cleanMobile.length() - 4));

        User user = new User();
        user.setUsername(targetUsername);
        user.setMobile(cleanMobile);
        user.setEmail(resolvedEmail);
        user.setFullName(resolvedFullName);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setStatus(UserStatus.ACTIVE);
        user.getRoles().add(role);

        User saved = userRepository.save(user);
        initializeUserServices(saved);

        log.info("Account created & AUTO APPROVED for user {} ({})", saved.getUsername(), saved.getMobile());
        return toView(saved);
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        refreshTokenRepository.findByTokenHash(sha256(refreshToken)).ifPresent(token -> {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
        });
    }

    private void initializeUserServices(User user) {
        if (userServiceRepository.findByUserIdAndServiceType(user.getId(), ServiceType.BBPS).isEmpty()) {
            UserService s = new UserService();
            s.setUser(user);
            s.setServiceType(ServiceType.BBPS);
            s.setIsEnabled(true);
            s.setEnabledBy("system");
            s.setEnabledAt(Instant.now());
            userServiceRepository.save(s);
        }
    }

    private boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }

    private AuthDtos.AuthResponse issueTokens(User user) {
        List<String> roles = user.getRoles().stream().map(r -> r.getName().name()).toList();
        String access = jwtService.createAccessToken(user.getId(), user.getUsername(), roles);
        String refreshRaw = UUID.randomUUID() + "." + UUID.randomUUID();
        String refreshHash = sha256(refreshRaw);

        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setTokenHash(refreshHash);
        rt.setExpiresAt(Instant.now().plusSeconds(appProperties.jwt().refreshTokenDays() * 86400));
        refreshTokenRepository.save(rt);

        return new AuthDtos.AuthResponse(
                access,
                refreshRaw,
                "Bearer",
                appProperties.jwt().accessTokenMinutes() * 60,
                toView(user)
        );
    }

    private AuthDtos.UserView toView(User user) {
        return new AuthDtos.UserView(
                user.getId().toString(),
                user.getUsername(),
                user.getMobile(),
                user.getEmail(),
                user.getFullName(),
                user.getStatus() == null ? null : user.getStatus().name(),
                user.getRoles().stream().map(r -> r.getName().name()).toList(),
                user.getCreatedAt()
        );
    }

    private RoleName resolveSelfRegistrationRole(String raw) {
        if (raw == null || raw.isBlank()) return RoleName.RETAILER;
        String normalized = raw.trim().replace('-', '_').replace(' ', '_').toUpperCase(Locale.ROOT);
        if ("ADMIN".equals(normalized) || "SUPER_ADMIN".equals(normalized) || "SYSTEM_ADMIN".equals(normalized) || "DEVELOPER".equals(normalized)) {
            log.warn("Security Alert: Blocked attempt to self-register privileged role: {}", normalized);
            throw new IllegalArgumentException("Admin accounts cannot be self-registered.");
        }
        return switch (normalized) {
            case "DISTRIBUTOR" -> RoleName.DISTRIBUTOR;
            case "SUPER_DISTRIBUTOR", "SUPERDISTRIBUTOR" -> RoleName.SUPER_DISTRIBUTOR;
            case "RETAILER" -> RoleName.RETAILER;
            default -> throw new IllegalArgumentException("Invalid registration role: " + raw);
        };
    }

    private RoleName resolveRoleForLogin(String raw) {
        if (raw == null || raw.isBlank()) return RoleName.RETAILER;
        String normalized = raw.trim().replace('-', '_').replace(' ', '_').toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "ADMIN" -> RoleName.ADMIN;
            case "DISTRIBUTOR" -> RoleName.DISTRIBUTOR;
            case "SUPER_DISTRIBUTOR", "SUPERDISTRIBUTOR" -> RoleName.SUPER_DISTRIBUTOR;
            default -> RoleName.RETAILER;
        };
    }

    @Override
    @Transactional
    public AuthDtos.AuthResponse issueTokensForUser(User user) {
        return issueTokens(user);
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to hash token");
        }
    }
}
