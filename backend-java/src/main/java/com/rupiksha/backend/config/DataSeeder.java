package com.rupiksha.backend.config;

import com.rupiksha.backend.domain.*;
import com.rupiksha.backend.repository.RoleRepository;
import com.rupiksha.backend.repository.UserRepository;
import com.rupiksha.backend.repository.UserServiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserServiceRepository userServiceRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    @Override
    public void run(String... args) {
        Arrays.stream(RoleName.values()).forEach(roleName ->
                roleRepository.findByName(roleName).orElseGet(() -> {
                    Role role = new Role();
                    role.setName(roleName);
                    return roleRepository.save(role);
                })
        );

        boolean localProfile = List.of(environment.getActiveProfiles()).contains("local");
        if (localProfile) {
            seedLocalTestUser();
        }
    }

    private void seedLocalTestUser() {
        User user = userRepository.findByMobile("9876543210").orElse(null);
        if (user == null) {
            Role retailerRole = roleRepository.findByName(RoleName.RETAILER).orElseThrow();
            user = new User();
            user.setUsername("9876543210");
            user.setMobile("9876543210");
            user.setEmail("9876543210@user.rupiksha.local");
            user.setFullName("Demo User");
            user.setPasswordHash(passwordEncoder.encode("User@1234"));
            user.setStatus(UserStatus.ACTIVE);
            user.getRoles().add(retailerRole);
            user = userRepository.save(user);
            log.info("Seeded local test user: mobile=9876543210");
        }

        final User savedUser = user;
        userServiceRepository.findByUserIdAndServiceType(savedUser.getId(), ServiceType.BBPS)
                .orElseGet(() -> {
                    UserService service = new UserService();
                    service.setUser(savedUser);
                    service.setServiceType(ServiceType.BBPS);
                    service.setIsEnabled(true);
                    service.setEnabledBy("local-seeder");
                    service.setEnabledAt(Instant.now());
                    return userServiceRepository.save(service);
                });
    }
}
