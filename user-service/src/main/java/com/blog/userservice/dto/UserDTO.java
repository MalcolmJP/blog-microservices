package com.blog.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Data sent to / returned by the User API.
 * id and createdAt are filled in by the server (ignored on input).
 */
public record UserDTO(
        Long id,

        @NotBlank(message = "username is required")
        @Size(min = 3, max = 50, message = "username must be between 3 and 50 characters")
        String username,

        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid email address")
        String email,

        @Size(max = 500, message = "bio must be at most 500 characters")
        String bio,

        LocalDateTime createdAt
) {
}
