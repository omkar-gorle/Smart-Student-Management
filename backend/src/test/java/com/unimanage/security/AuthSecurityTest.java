package com.unimanage.security;

import com.unimanage.controller.AuthController;
import com.unimanage.dto.AuthDtos.LoginRequest;
import com.unimanage.entity.Role;
import com.unimanage.entity.UserAccount;
import com.unimanage.exception.ApiException;
import com.unimanage.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class AuthSecurityTest {
    @Test
    void invalidLoginLocksAccountAtFiveFailedAttempts() {
        var authenticationManager = mock(AuthenticationManager.class);
        var users = mock(UserAccountRepository.class);
        var jwt = mock(JwtService.class);
        var passwords = mock(PasswordEncoder.class);
        var user = new UserAccount();
        user.setUsername("student");
        user.setFailedAttempts(4);

        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));
        when(users.findByUsername("student")).thenReturn(Optional.of(user));

        var controller = new AuthController(authenticationManager, users, jwt, passwords);
        var exception = assertThrows(ApiException.class,
            () -> controller.login(new LoginRequest("student", "wrong")));

        assertEquals(401, exception.getStatus());
        assertEquals(5, user.getFailedAttempts());
        assertEquals(true, user.isAccountLocked());
        verify(users).save(user);
    }

    @Test
    void disabledAccountCannotLogin() {
        var authenticationManager = mock(AuthenticationManager.class);
        var users = mock(UserAccountRepository.class);
        var jwt = mock(JwtService.class);
        var passwords = mock(PasswordEncoder.class);
        var user = new UserAccount();
        user.setUsername("disabled");
        user.setEnabled(false);
        user.setRole(Role.STUDENT);

        when(users.findByUsername("disabled")).thenReturn(Optional.of(user));

        var controller = new AuthController(authenticationManager, users, jwt, passwords);
        var exception = assertThrows(ApiException.class,
            () -> controller.login(new LoginRequest("disabled", "password")));

        assertEquals(401, exception.getStatus());
    }

    @Test
    void successfulLoginResetsFailedAttempts() {
        var authenticationManager = mock(AuthenticationManager.class);
        var users = mock(UserAccountRepository.class);
        var jwt = mock(JwtService.class);
        var passwords = mock(PasswordEncoder.class);
        var user = new UserAccount();
        user.setUsername("student");
        user.setEmail("student@example.com");
        user.setEnabled(true);
        user.setAccountLocked(false);
        user.setFailedAttempts(3);
        user.setRole(Role.STUDENT);

        when(users.findByUsername("student")).thenReturn(Optional.of(user));
        when(jwt.generate(user)).thenReturn("test-token");

        var controller = new AuthController(authenticationManager, users, jwt, passwords);
        controller.login(new LoginRequest("student", "correct-password"));

        assertEquals(0, user.getFailedAttempts());
        verify(users).save(user);
    }
}
