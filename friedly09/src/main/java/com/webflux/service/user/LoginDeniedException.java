package com.webflux.service.user;

public class LoginDeniedException extends RuntimeException {
    public LoginDeniedException() {
    }

    public LoginDeniedException(String message) {
        super(message);
    }
}
