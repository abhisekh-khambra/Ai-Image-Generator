package com.avi.aiimagegenerator.config;

import com.avi.aiimagegenerator.domain.Role;
import com.avi.aiimagegenerator.domain.User;
import com.avi.aiimagegenerator.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrap {
    @Bean
    CommandLineRunner seedAdmin(AppProperties properties, UserRepository users, PasswordEncoder passwordEncoder) {
        return args -> {
            String email = properties.admin().email();
            String password = properties.admin().password();
            if (email == null || email.isBlank() || password == null || password.isBlank()) {
                return;
            }

            users.findByEmail(email.trim().toLowerCase()).ifPresentOrElse(existing -> {
                if (existing.getRole() != Role.ADMIN) {
                    existing.setRole(Role.ADMIN);
                    users.save(existing);
                }
            }, () -> {
                User admin = new User();
                admin.setName(properties.admin().name());
                admin.setEmail(email.trim().toLowerCase());
                admin.setPassword(passwordEncoder.encode(password));
                admin.setRole(Role.ADMIN);
                users.save(admin);
            });
        };
    }
}
