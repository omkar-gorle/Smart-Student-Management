package com.unimanage.config;

import com.unimanage.entity.Role;
import com.unimanage.entity.UserAccount;
import com.unimanage.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("prod")
public class ProductionAdminSeeder {
    @Bean
    CommandLineRunner provisionAdmin(UserAccountRepository users, PasswordEncoder passwords,
            @Value("${BOOTSTRAP_ADMIN_USERNAME:}") String username,
            @Value("${BOOTSTRAP_ADMIN_EMAIL:}") String email,
            @Value("${BOOTSTRAP_ADMIN_PASSWORD:}") String password) {
        return args -> {
            if (username.isBlank() || email.isBlank() || password.isBlank()) return;
            if (password.length() < 12) {
                throw new IllegalStateException("BOOTSTRAP_ADMIN_PASSWORD must contain at least 12 characters");
            }
            if (users.count() != 0) return;
            var admin = new UserAccount();
            admin.setUsername(username);
            admin.setEmail(email);
            admin.setPasswordHash(passwords.encode(password));
            admin.setRole(Role.ADMIN);
            users.save(admin);
        };
    }
}
