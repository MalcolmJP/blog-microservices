package com.blog.userservice.exception;

/** Thrown when a username or email is already taken. Mapped to HTTP 409. */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
