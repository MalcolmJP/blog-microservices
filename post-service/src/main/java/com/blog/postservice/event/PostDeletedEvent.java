package com.blog.postservice.event;

/** Published (routing key "post.deleted") after a post is deleted. */
public record PostDeletedEvent(Long postId, Long authorId) {
}
