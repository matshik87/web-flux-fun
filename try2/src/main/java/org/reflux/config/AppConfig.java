package org.reflux.config;

import lombok.extern.slf4j.Slf4j;
import org.reflux.bookstore.IndexHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;

@Slf4j
@Configuration
public class AppConfig {
    @Bean
    RouterFunction<ServerResponse> indexFunctionHandler(IndexHandler indexHandler) {
        return RouterFunctions.route(GET("/test"), indexHandler::sayHi)
                .andRoute(GET("/index"), indexHandler::processRequest)
                .andRoute(GET("/index/{id}"), indexHandler::processRequestId)
                .filter((request, next) -> {
                    log.debug("Before invoking - Path: [{}], variables: [{}], query params: [{}], method: [{}]",
                            request.path(), request.pathVariables(), request.queryParams(), request.methodName());
                    return next.handle(request);
                });
    }
}
