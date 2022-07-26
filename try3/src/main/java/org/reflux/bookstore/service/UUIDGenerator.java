package org.reflux.bookstore.service;


import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UUIDGenerator implements OrderIdGenerator {
    @Override
    public String generate() {
        return UUID.randomUUID().toString();
    }
}
