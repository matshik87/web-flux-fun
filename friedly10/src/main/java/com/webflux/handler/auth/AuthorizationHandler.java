package com.webflux.handler.auth;

import com.webflux.model.dto.LoginRequest;
import com.webflux.model.dto.MFALoginRequest;
import com.webflux.model.dto.SignupRequest;
import com.webflux.service.auth.AuthService;
import com.webflux.service.user.LoginDeniedException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
public class AuthorizationHandler {
    private final AuthService authService;

    public AuthorizationHandler(AuthService authService) {
        this.authService = authService;
    }

    public Mono<ServerResponse> signUp(ServerRequest request) {
        return request.bodyToMono(SignupRequest.class)
                .flatMap(authService::signup)
                .flatMap(response -> ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response))
                .onErrorResume(throwable -> ServerResponse.badRequest().bodyValue(throwable));
    }

    public Mono<ServerResponse> mfaSignUp(ServerRequest request) {
        return request.bodyToMono(SignupRequest.class)
                .flatMap(authService::signupMFA)
                .flatMap(response -> ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response))
                .onErrorResume(throwable -> ServerResponse.badRequest().bodyValue(throwable));
    }

    public Mono<ServerResponse> login(ServerRequest request) {
        return request.bodyToMono(LoginRequest.class)
                .flatMap(authService::login)
                .flatMap(response -> ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response))
                .switchIfEmpty(ServerResponse.notFound().build())
                .onErrorResume(throwable -> {
                    if (throwable instanceof LoginDeniedException) {
                        return ServerResponse.badRequest().bodyValue("Email or/and password is/are invalid");
                    }
                    return ServerResponse.status(500).build();
                });
    }

    public Mono<ServerResponse> mfaLogin(ServerRequest request) {
        return request.bodyToMono(MFALoginRequest.class)
                .flatMap(authService::loginMFA)
                .flatMap(response -> ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response))
                .switchIfEmpty(ServerResponse.notFound().build())
                .onErrorResume(throwable -> {
                    if (throwable instanceof LoginDeniedException) {
                        return ServerResponse.badRequest().bodyValue("Email or/and password is/are invalid");
                    }
                    return ServerResponse.status(500).build();
                });
    }
}
