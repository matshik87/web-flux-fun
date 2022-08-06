package com.webflux.model.validator;

import reactor.core.publisher.Mono;

public interface BaseValidator<T> {
    Mono<T> validate(T data);
}
