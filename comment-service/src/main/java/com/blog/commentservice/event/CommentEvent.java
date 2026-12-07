package com.blog.commentservice.event;

/** Published with routing key "comment.created" or "comment.deleted". */
public record CommentEvent(Long commentId, Long postId, Long userId) {
}
