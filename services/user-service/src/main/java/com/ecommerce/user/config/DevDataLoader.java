package com.ecommerce.user.config;

import com.ecommerce.user.domain.User;
import com.ecommerce.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DevDataLoader implements CommandLineRunner {

    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Dev user data already loaded, skipping");
            return;
        }

        log.info("Loading dev sample users...");

        userRepository.save(User.builder()
                .email("demo@example.com")
                .firstName("Demo")
                .lastName("User")
                .password("password123")
                .phone("555-0100")
                .build());

        userRepository.save(User.builder()
                .email("admin@example.com")
                .firstName("Admin")
                .lastName("User")
                .password("admin123")
                .phone("555-0101")
                .build());

        log.info("Loaded 2 demo users (demo@example.com / admin@example.com)");
    }
}
