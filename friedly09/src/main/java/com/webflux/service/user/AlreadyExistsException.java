package com.webflux.service.user;

public class AlreadyExistsException extends RuntimeException {
    public AlreadyExistsException() {
    }

    public AlreadyExistsException(String message) {
        super(message);
    }

    @Override
    public String toString() {
        return getMessage();
    }
}
