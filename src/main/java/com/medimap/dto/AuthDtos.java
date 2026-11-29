package com.medimap.dto;

import com.medimap.entity.User;
import jakarta.validation.constraints.*;

public class AuthDtos {
    public record RegisterRequest(@NotBlank String fullName, @NotBlank @Email String email, @NotBlank @Size(min = 6) String password) {}
    public record LoginRequest(@NotBlank String email, @NotBlank String password) {}
    public record UserDto(Long id, String fullName, String email, String role, Long pharmacyId) {
        public static UserDto of(User u) { return new UserDto(u.getId(), u.getFullName(), u.getEmail(), u.getRole().name(), u.getPharmacyId()); }
    }
    public record SessionDto(String token, UserDto user) {}
}
