package com.janani.taskmanagement.config;

import com.janani.taskmanagement.entity.Role;
import com.janani.taskmanagement.entity.User;
import com.janani.taskmanagement.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrap {

    /**
     * Runs at startup (only in default/dev profile) and creates the admin user
     * if one with that email does not already exist.
     */
    @Bean
    @Profile("!prod")
    public CommandLineRunner seedAdmin(UserRepository userRepository,
                                      PasswordEncoder passwordEncoder) {
        return args -> {
            String adminEmail = "admin@taskmanager.local";
            if (!userRepository.existsByEmail(adminEmail)) {
                User admin = new User(
                        "Admin",
                        adminEmail,
                        passwordEncoder.encode("Admin@123"),
                        Role.ADMIN
                );
                userRepository.save(admin);
                System.out.println("[AdminBootstrap] Admin user created: " + adminEmail);
            } else {
                System.out.println("[AdminBootstrap] Admin user already exists, skipping.");
            }
        };
    }
}
