package com.webflux.service.user;

import com.webflux.model.dto.SignUpRequest;
import com.webflux.model.dto.SignUpResponse;
import reactor.core.publisher.Mono;

public interface UserService {
    Mono<SignUpResponse> signUp(SignUpRequest request);

    Mono<SignUpResponse> login(SignUpRequest request);
}
