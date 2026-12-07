package com.blog.commentservice.entity;

/**
 * Moderation state of a comment.
 * APPROVED - visible on the post
 * FLAGGED  - contains a banned word, hidden until a moderator reviews it
 * REJECTED - hidden by a moderator
 */
public enum CommentStatus {
    APPROVED,
    FLAGGED,
    REJECTED
}
