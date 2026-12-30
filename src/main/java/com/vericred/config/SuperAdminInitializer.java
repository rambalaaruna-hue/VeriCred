package com.vericred.config;

import com.vericred.entity.User;
import com.vericred.enums.Role;
import com.vericred.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SuperAdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.super-admin.email:}")
    private String adminEmail;

    @Value("${app.super-admin.password:}")
    private String adminPassword;

    public SuperAdminInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (adminEmail.isBlank() || adminPassword.isBlank()) {
            System.out.println("SUPER_ADMIN initialization skipped: credentials not configured.");
            return;
        }

        if (adminPassword.length() < 12) {
            throw new IllegalStateException(
                    "SUPER_ADMIN password must contain at least 12 characters.");
        }

        String email = adminEmail.trim().toLowerCase();

        var existingUser = userRepository.findByEmail(email);

        if (existingUser.isPresent()) {
            if (existingUser.get().getRole() != Role.SUPER_ADMIN) {
                throw new IllegalStateException(
                        "Configured SUPER_ADMIN email belongs to another role.");
            }
            return;
        }

        User admin = new User();
        admin.setFullName("VeriCred Super Admin");
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRole(Role.SUPER_ADMIN);
        admin.setEnabled(true);

        userRepository.save(admin);

        System.out.println("SUPER_ADMIN account initialized successfully.");
    }
}