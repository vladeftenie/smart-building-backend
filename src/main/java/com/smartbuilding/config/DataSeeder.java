package com.smartbuilding.config;

import com.smartbuilding.entity.User;
import com.smartbuilding.enums.UserRole;
import com.smartbuilding.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataSeeder.class);
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@smartbuilding.com")) {
            User admin = User.builder()
                    .name("Admin")
                    .email("admin@smartbuilding.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(UserRole.ADMIN)
                    .build();
            userRepository.save(admin);
            logger.info("Default admin user created: admin@smartbuilding.com / admin123");
        }
    }
}
