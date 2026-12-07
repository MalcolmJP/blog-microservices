package com.blog.commentservice.exception;

public class ServiceUnavailableException extends RuntimeException {

    public ServiceUnavailableException(String serviceName, Throwable cause) {
        super(serviceName + " is unavailable: " + cause.getMessage(), cause);
    }
}
