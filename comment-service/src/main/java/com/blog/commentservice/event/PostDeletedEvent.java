package com.blog.commentservice.event;

/** Received from the Post Service (routing key "post.deleted"). */
public record PostDeletedEvent(Long postId, Long authorId) {
}
