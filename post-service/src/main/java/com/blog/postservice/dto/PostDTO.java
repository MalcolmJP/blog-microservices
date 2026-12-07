package com.blog.postservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;


public record PostDTO(
        Long id,

        @NotBlank(message = "title is required")
        @Size(max = 200, message = "title must be at most 200 characters")
        String title,

        @NotBlank(message = "content is required")
        @Size(max = 10000, message = "content must be at most 10000 characters")
        String content,

        LocalDateTime publishDate,

        LocalDateTime updatedAt,

        @NotNull(message = "authorId is required")
        Long authorId,

        Long commentCount
) {
}
