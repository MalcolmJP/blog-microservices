package com.blog.commentservice.event;

public record CommentEvent(Long commentId, Long postId, Long userId) {
}
