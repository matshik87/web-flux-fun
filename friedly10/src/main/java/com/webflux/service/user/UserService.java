package com.webflux.service.user;

import com.webflux.model.dto.SignupRequest;
import com.webflux.model.dto.SignupResponse;
import reactor.core.publisher.Mono;

public interface UserService {
    Mono<SignupResponse> signUp(SignupRequest request);

    Mono<SignupResponse> login(SignupRequest request);
}
