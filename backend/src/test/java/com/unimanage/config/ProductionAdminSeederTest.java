package com.unimanage.config;

import com.unimanage.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ProductionAdminSeederTest {
    @Test
    void rejectsWeakBootstrapPassword() {
        var users = mock(UserAccountRepository.class);
        var encoder = mock(PasswordEncoder.class);
        var seeder = new ProductionAdminSeeder();
        var runner = seeder.provisionAdmin(users, encoder,
            "admin", "admin@example.com", "weak");
        when(users.count()).thenReturn(0L);

        assertThrows(IllegalStateException.class, () -> runner.run());
        verifyNoInteractions(encoder);
    }

    @Test
    void doesNotProvisionWhenUsersExist() throws Exception {
        var users = mock(UserAccountRepository.class);
        var encoder = mock(PasswordEncoder.class);
        var seeder = new ProductionAdminSeeder();
        var runner = seeder.provisionAdmin(users, encoder,
            "admin", "admin@example.com", "StrongBootstrapPassword123");
        when(users.count()).thenReturn(1L);

        runner.run();
        verifyNoInteractions(encoder);
    }
}
