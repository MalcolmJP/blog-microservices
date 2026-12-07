package com.blog.postservice.dto;

import java.time.LocalDateTime;

public record UserDTO(
        Long id,
        String username,
        String email,
        String bio,
        LocalDateTime createdAt
) {
}
