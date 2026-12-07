package com.blog.postservice.exception;

/** Thrown when a user tries to change something they do not own. Mapped to HTTP 403. */
public class ForbiddenOperationException extends RuntimeException {

    public ForbiddenOperationException(String message) {
        super(message);
    }
}
