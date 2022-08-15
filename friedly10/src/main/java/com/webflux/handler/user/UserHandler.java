package com.webflux.handler.user;

import com.webflux.model.dto.SignupRequest;
import com.webflux.service.user.LoginDeniedException;
import com.webflux.service.user.UserService;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
public class UserHandler {
    private final UserService userService;

    public UserHandler(UserService userService) {
        this.userService = userService;
    }

    public Mono<ServerResponse> signUp(ServerRequest request) {
        return request.bodyToMono(SignupRequest.class)
                .flatMap(userService::signUp)
                .flatMap(response -> ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response))
                .onErrorResume(throwable -> ServerResponse.badRequest().bodyValue(throwable));
    }

    public Mono<ServerResponse> login(ServerRequest request) {
        return request.bodyToMono(SignupRequest.class)
                .flatMap(userService::login)
                .flatMap(response -> ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response))
                .switchIfEmpty(ServerResponse.notFound().build())
                .onErrorResume(throwable -> {
                    if (throwable instanceof LoginDeniedException) {
                        return ServerResponse.badRequest().bodyValue("Email or/and password is/are invalid");
                    }
                    return ServerResponse.status(500).build();
                });
    }

    public Mono<ServerResponse> sayHi(ServerRequest request) {
        return ServerResponse.ok().bodyValue("Hi There!");
    }
}
