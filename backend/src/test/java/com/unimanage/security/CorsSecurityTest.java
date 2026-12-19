package com.unimanage.security;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class CorsSecurityTest {
    @Test
    void corsAllowlistRejectsUnapprovedOrigin() {
        var config = new SecurityConfig(org.mockito.Mockito.mock(JwtAuthenticationFilter.class));
        ReflectionTestUtils.setField(config, "allowedOrigin", "http://localhost:5173");
        var source = config.corsConfigurationSource();
        var request = mockRequest("https://evil.example");
        var cors = source.getCorsConfiguration(request);
        assertNotNull(cors);
        assertNull(cors.checkOrigin("https://evil.example"));
    }

    @Test
    void corsAllowlistAcceptsConfiguredOrigin() {
        var config = new SecurityConfig(org.mockito.Mockito.mock(JwtAuthenticationFilter.class));
        ReflectionTestUtils.setField(config, "allowedOrigin", "http://localhost:5173");
        var source = config.corsConfigurationSource();
        var request = mockRequest("http://localhost:5173");
        var cors = source.getCorsConfiguration(request);
        assertNotNull(cors);
        assertNotNull(cors.checkOrigin("http://localhost:5173"));
    }

    private static jakarta.servlet.http.HttpServletRequest mockRequest(String origin) {
        var request = org.mockito.Mockito.mock(jakarta.servlet.http.HttpServletRequest.class);
        var mapping = org.mockito.Mockito.mock(jakarta.servlet.http.HttpServletMapping.class);
        org.mockito.Mockito.when(mapping.getMappingMatch()).thenReturn(null);
        org.mockito.Mockito.when(request.getHttpServletMapping()).thenReturn(mapping);
        org.mockito.Mockito.when(request.getContextPath()).thenReturn("");
        org.mockito.Mockito.when(request.getServletPath()).thenReturn("");
        org.mockito.Mockito.when(request.getRequestURI()).thenReturn("/api/v1/courses");
        org.mockito.Mockito.when(request.getScheme()).thenReturn("http");
        org.mockito.Mockito.when(request.getServerName()).thenReturn("localhost");
        org.mockito.Mockito.when(request.getServerPort()).thenReturn(5173);
        org.mockito.Mockito.when(request.getHeader("Origin")).thenReturn(origin);
        return request;
    }
}
