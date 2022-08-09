package com.webflux.service.token;

public interface TokenManager {
    String issueToken(String userId);
}
