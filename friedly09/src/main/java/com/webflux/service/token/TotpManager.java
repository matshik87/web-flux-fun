package com.webflux.service.token;

public interface TotpManager {
    String generateSecret();

    boolean validateCode(String code, String secret);
}
