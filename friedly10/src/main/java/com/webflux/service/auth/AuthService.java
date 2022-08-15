package com.webflux.service.auth;

import com.webflux.model.dto.*;
import reactor.core.publisher.Mono;

public interface AuthService {
    Mono<SignupResponse> signup (SignupRequest request);

    Mono<LoginResponse> login (LoginRequest request);

    Mono<MFASignupResponse> signupMFA (SignupRequest request);

    Mono<LoginResponse> loginMFA (MFALoginRequest request);

    Mono<String> parseToken (String token);
}
