package com.unimanage.dto;

import com.unimanage.entity.Role;
import jakarta.validation.constraints.NotBlank;

public class AuthDtos {
    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
    public record LoginResponse(String token, long expiresIn, UserInfo user) {}
    public record UserInfo(Long id, String username, String email, Role role) {}
}
