package com.unimanage.security;

import com.unimanage.entity.Role;
import com.unimanage.entity.UserAccount;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    @Test
    void rejectsShortJwtSecret() {
        assertThrows(IllegalArgumentException.class,
            () -> new JwtService("too-short", 3600000));
    }

    @Test
    void generatesAndVerifiesJwt() {
        var service = new JwtService("A-test-secret-that-is-at-least-32-characters", 3600000);
        var user = new UserAccount();
        user.setUsername("test-admin");
        user.setRole(Role.ADMIN);
        var token = service.generate(user);
        assertEquals("test-admin", service.parse(token).getPayload().getSubject());
    }
}
