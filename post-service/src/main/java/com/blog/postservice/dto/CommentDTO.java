package com.blog.postservice.dto;

import java.time.LocalDateTime;

public record CommentDTO(
        Long id,
        String text,
        LocalDateTime commentDate,
        Long postId,
        Long userId,
        String status
) {
}
