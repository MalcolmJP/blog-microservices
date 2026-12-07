package com.blog.postservice.event;

public record PostDeletedEvent(Long postId, Long authorId) {
}
