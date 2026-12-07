package com.blog.postservice.event;

public record CommentEvent(Long commentId, Long postId, Long userId) {
}
