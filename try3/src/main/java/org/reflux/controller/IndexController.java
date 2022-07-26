package org.reflux.controller;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;

import java.time.Duration;
import java.util.Arrays;
import java.util.stream.Stream;

@Slf4j
@RestController
public class IndexController {
    private final ApplicationContext applicationContext;

    public IndexController(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @ResponseStatus(HttpStatus.OK)
    @GetMapping(produces = {MediaType.TEXT_EVENT_STREAM_VALUE})
    Mono<String> worksResponse() {
        log.debug("Responding with string");
        return Mono.just("It works!");
    }

    @ResponseStatus(HttpStatus.OK)
    @GetMapping(value = "/concat", produces = {MediaType.TEXT_EVENT_STREAM_VALUE})
    Flux<String> concat() {
        log.debug("Responding with concat Flux");
        Flux<String> first = Flux.just("X", "Y");
        Flux<String> second = Flux.just("Z", "T");
        return first.concatWith(second);
    }

    @ResponseStatus(HttpStatus.OK)
    @GetMapping(value = "/merge", produces = {MediaType.TEXT_EVENT_STREAM_VALUE})
    Flux<String> merge() {
        log.debug("Responding with merge Flux");
        Flux<String> first = Flux.just("X", "Y");
        Flux<String> second = Flux.just("Z", "T");
        return first.mergeWith(second);
    }

    @ResponseStatus(HttpStatus.OK)
    @GetMapping(value = "/zip", produces = {MediaType.TEXT_EVENT_STREAM_VALUE})
    Flux<String> zipWith() {
        log.debug("Responding with zip Flux");
        Flux<String> first = Flux.just("X", "Y");
        Flux<String> second = Flux.just("Z", "T");
        return first.mergeWith(second).zipWith(Flux.just(1L, 2L)).map(Tuple2::getT1);
    }

    @ResponseStatus(HttpStatus.OK)
    @GetMapping(value = "/debug", produces = {MediaType.APPLICATION_STREAM_JSON_VALUE})
    Flux<Pair<String, String>> debug(ServerWebExchange exchange) {
        log.debug("Responding with beans Flux");
        var agent = exchange.getRequest().getHeaders().get("user-agent");
        var requestId = exchange.getRequest().getId();
        log.debug("Request: {} invoked by agents: {}", requestId, agent);
        if (!CollectionUtils.isEmpty(agent) && agent.stream().anyMatch(a -> a.startsWith("curl"))) {
            ResponseCookie devCookie = ResponseCookie.from("Invoking.Environment.Cookie", "dev")
                    .maxAge(Duration.ofMinutes(5)).build();
            exchange.getResponse().addCookie(devCookie);
        }
        Stream<Pair<String, String>> beans = Arrays.stream(applicationContext.getBeanDefinitionNames())
                .map(beanName -> Pair.of(beanName, applicationContext.getBean(beanName).getClass().getSimpleName()));
        return Flux.fromStream(beans).zipWith(Flux.interval(Duration.parse("PT1s"))).map(Tuple2::getT1);
    }
}
