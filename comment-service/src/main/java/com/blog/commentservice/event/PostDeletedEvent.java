package com.blog.commentservice.event;

public record PostDeletedEvent(Long postId, Long authorId) {
}
