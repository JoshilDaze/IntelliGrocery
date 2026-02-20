package com.intelligrocery.config;

import com.intelligrocery.entity.AppUser;
import com.intelligrocery.enums.Role;
import com.intelligrocery.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds the database with a default admin user on startup if no users exist.
 * Credentials: admin / admin123  (change immediately in production!)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository userRepository;
    private final PasswordEncoder   passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            createDefaultUsers();
        }
    }

    private void createDefaultUsers() {
        AppUser admin = AppUser.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .fullName("System Administrator")
                .role(Role.ROLE_ADMIN)
                .build();

        AppUser manager = AppUser.builder()
                .username("manager")
                .password(passwordEncoder.encode("manager123"))
                .fullName("Store Manager")
                .role(Role.ROLE_MANAGER)
                .build();

        AppUser staff = AppUser.builder()
                .username("staff")
                .password(passwordEncoder.encode("staff123"))
                .fullName("Store Staff")
                .role(Role.ROLE_STAFF)
                .build();

        userRepository.save(admin);
        userRepository.save(manager);
        userRepository.save(staff);

        log.info("✅ Default users seeded: admin / manager / staff");
    }
}
