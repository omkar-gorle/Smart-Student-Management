package com.unimanage.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {
    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void rejectsExistingJwtForDisabledAccount() throws Exception {
        var jwt = mock(JwtService.class);
        var users = mock(UserDetailsServiceImpl.class);
        var jws = mock(Jws.class);
        var claims = mock(Claims.class);
        var request = mock(HttpServletRequest.class);
        var response = mock(HttpServletResponse.class);
        var chain = mock(FilterChain.class);

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwt.parse("valid-token")).thenReturn(jws);
        when(jws.getPayload()).thenReturn(claims);
        when(claims.getSubject()).thenReturn("disabled-user");
        when(users.loadUserByUsername("disabled-user")).thenReturn(
            new User("disabled-user", "hash", false, true, true, true,
                java.util.List.of(new SimpleGrantedAuthority("ROLE_STUDENT"))));

        var filter = new JwtAuthenticationFilter(jwt, users);
        filter.doFilterInternal(request, response, chain);

        verify(response).sendError(HttpServletResponse.SC_UNAUTHORIZED, "Account is disabled or locked");
        verify(chain, never()).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void rejectsExistingJwtForLockedAccount() throws Exception {
        var jwt = mock(JwtService.class);
        var users = mock(UserDetailsServiceImpl.class);
        var jws = mock(Jws.class);
        var claims = mock(Claims.class);
        var request = mock(HttpServletRequest.class);
        var response = mock(HttpServletResponse.class);
        var chain = mock(FilterChain.class);

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwt.parse("valid-token")).thenReturn(jws);
        when(jws.getPayload()).thenReturn(claims);
        when(claims.getSubject()).thenReturn("locked-user");
        when(users.loadUserByUsername("locked-user")).thenReturn(
            new User("locked-user", "hash", true, true, true, false,
                java.util.List.of(new SimpleGrantedAuthority("ROLE_STUDENT"))));

        var filter = new JwtAuthenticationFilter(jwt, users);
        filter.doFilterInternal(request, response, chain);

        verify(response).sendError(HttpServletResponse.SC_UNAUTHORIZED, "Account is disabled or locked");
        verify(chain, never()).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}
