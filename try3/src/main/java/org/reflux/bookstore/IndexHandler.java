package org.reflux.bookstore;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;

import java.time.Duration;
import java.util.Arrays;
import java.util.stream.Stream;

@Slf4j
@Component
public class IndexHandler {
    private static final String PARAM_NAME = "id";
    private static final String INVOCATION_COOKIE_NAME = "Invocation.Action";
    private final ApplicationContext applicationContext;

    public IndexHandler(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    public Mono<ServerResponse> processRequest(ServerRequest request) {
        log.debug("Responding with beans Flux");
        ServerWebExchange exchange = request.exchange();
        var agent = exchange.getRequest().getHeaders().get("user-agent");
        var requestId = exchange.getRequest().getId();
        log.debug("Request: {} invoked by agents: {}", requestId, agent);
        if (!CollectionUtils.isEmpty(agent) && agent.stream().anyMatch(a -> a.startsWith("curl"))) {
            exchange.getResponse().addCookie(getCookie("dev", 5L));
        }
        Stream<Pair<String, String>> beans = Arrays.stream(applicationContext.getBeanDefinitionNames())
                .map(beanName -> Pair.of(beanName, applicationContext.getBean(beanName).getClass().getSimpleName()));
        return ServerResponse.ok()
                .cookie(getCookie("sayHi", 1L))
                .contentType(MediaType.APPLICATION_STREAM_JSON)
                .body(Flux.fromStream(beans).zipWith(Flux.interval(Duration.parse("PT1s"))).map(Tuple2::getT1), Pair.class);
    }

    public Mono<ServerResponse> sayHi(ServerRequest request) {
        return ServerResponse.ok().cookie(getCookie("sayHi", 1L))
                .bodyValue("Hi There Stranger");
    }

    public Mono<ServerResponse> processRequestId(ServerRequest request) {
        String pathId = request.pathVariable(PARAM_NAME);
        log.debug("Responding for id {} with id", pathId);
        return ServerResponse.ok().cookie(getCookie("withId", 1L)).bodyValue("RequestId: " + pathId);
    }

    private ResponseCookie getCookie(String cookieValue, long minutes) {
        return ResponseCookie.from(INVOCATION_COOKIE_NAME, cookieValue).maxAge(Duration.ofMinutes(minutes)).build();
    }
}
