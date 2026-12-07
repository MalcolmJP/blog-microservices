package com.blog.commentservice.dto;

import com.blog.commentservice.entity.CommentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Data sent to / returned by the Comment API.
 * Input:  text, postId, userId
 * Output: all fields (status is set by moderation)
 */
public record CommentDTO(
        Long id,

        @NotBlank(message = "text is required")
        @Size(max = 2000, message = "text must be at most 2000 characters")
        String text,

        LocalDateTime commentDate,

        @NotNull(message = "postId is required")
        Long postId,

        @NotNull(message = "userId is required")
        Long userId,

        CommentStatus status
) {
}
