package com.blog.postservice.event;

/** Received from the User Service (routing key "user.deleted"). */
public record UserDeletedEvent(Long userId) {
}
