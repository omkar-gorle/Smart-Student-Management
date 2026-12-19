package com.unimanage.security;

import com.unimanage.entity.Role;
import com.unimanage.entity.UserAccount;
import org.junit.jupiter.api.Test;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    @Test
    void rejectsShortJwtSecret() {
        assertThrows(IllegalArgumentException.class,
            () -> new JwtService("too-short", 3600000));
    }

    @Test
    void rejectsMissingJwtSecret() {
        assertThrows(IllegalArgumentException.class,
            () -> new JwtService(null, 3600000));
    }

    @Test
    void rejectsExpiredJwt() throws InterruptedException {
        var service = new JwtService("A-test-secret-that-is-at-least-32-characters", -1);
        var user = new UserAccount();
        user.setUsername("expired-user");
        user.setRole(Role.STUDENT);
        var token = service.generate(user);
        assertThrows(ExpiredJwtException.class, () -> service.parse(token));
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

    @Test
    void rejectsTamperedJwtSignature() {
        var issuer = new JwtService("IssuerSecretThatIsAtLeast32CharactersLong", 3600000);
        var verifier = new JwtService("VerifierSecretThatIsAtLeast32CharactersLong", 3600000);
        var user = new UserAccount();
        user.setUsername("test-admin");
        user.setRole(Role.ADMIN);
        var token = issuer.generate(user);
        assertThrows(JwtException.class, () -> verifier.parse(token));
    }
}
