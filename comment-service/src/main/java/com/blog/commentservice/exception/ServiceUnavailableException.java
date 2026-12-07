package com.blog.commentservice.exception;

/** Thrown when another microservice cannot be reached. Mapped to HTTP 503. */
public class ServiceUnavailableException extends RuntimeException {

    public ServiceUnavailableException(String serviceName, Throwable cause) {
        super(serviceName + " is unavailable: " + cause.getMessage(), cause);
    }
}
