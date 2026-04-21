package com.fincrime.detection.config;

import com.fincrime.detection.entity.User;
import com.fincrime.detection.enums.Role;
import com.fincrime.detection.repository.BlacklistedAccountRepository;
import com.fincrime.detection.repository.UserRepository;
import com.fincrime.detection.util.AccountUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds default admin and demo user accounts on first startup.
 * Only runs if no users exist in the database.
 */
@Component
@Profile("!test")
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final BlacklistedAccountRepository blacklistedAccountRepository;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            seedAdmin();
            seedDemoUser();
            log.info("✅ Database seeded with default admin and demo user");
        } else {
            log.info("Database already has users — skipping seed");
        }
    }

    private void seedAdmin() {
        User admin = User.builder()
                .firstName("System")
                .lastName("Admin")
                .email("admin@fincrime.com")
                .password(passwordEncoder.encode("Admin@1234"))
                .accountNumber(AccountUtils.generateAccountNumber())
                .location("Mumbai, Maharashtra")
                .latitude(19.0760)
                .longitude(72.8777)
                .phoneNumber("+91-9000000001")
                .role(Role.ROLE_ADMIN)
                .build();
        userRepository.save(admin);
        log.info("Admin account created → email: admin@fincrime.com | password: Admin@1234");
    }

    private void seedDemoUser() {
        User user = User.builder()
                .firstName("Arjun")
                .lastName("Sharma")
                .email("arjun@demo.com")
                .password(passwordEncoder.encode("User@1234"))
                .accountNumber(AccountUtils.generateAccountNumber())
                .location("Delhi, India")
                .latitude(28.6139)
                .longitude(77.2090)
                .phoneNumber("+91-9000000002")
                .role(Role.ROLE_USER)
                .build();
        userRepository.save(user);
        log.info("Demo user created → email: arjun@demo.com | password: User@1234");
    }
}
