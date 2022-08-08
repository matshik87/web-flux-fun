package com.webflux.service.token;

import org.springframework.stereotype.Service;

@Service
public class SimpleTokenManager implements TokenManager{
    @Override
    public String issueToken(String userId) {
        return "fsdfsdffsfsdfsdfsfsdfdfsfsdfsffsd";
    }
}
