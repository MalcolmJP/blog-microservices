package com.blog.userservice.event;

/** Published to RabbitMQ (routing key "user.deleted") after a user is deleted. */
public record UserDeletedEvent(Long userId) {
}
