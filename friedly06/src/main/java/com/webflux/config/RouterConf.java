package com.webflux.config;

import com.webflux.handler.CustomerHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;

@Slf4j
@Configuration
public class RouterConf {

    private static final String CUSTOMERS_ROOT = "/customers";
    public static final String CUSTOMERS_ID_ROOT = "/customers/{id}";

    @Bean
    RouterFunction<ServerResponse> customerEndpoint(CustomerHandler handler) {
        return RouterFunctions.route(POST(CUSTOMERS_ROOT).and(accept(MediaType.APPLICATION_JSON)), handler::createCustomer)
                .andRoute(PUT(CUSTOMERS_ID_ROOT).and(accept(MediaType.APPLICATION_JSON)), handler::updateCustomer)
                .andRoute(DELETE(CUSTOMERS_ID_ROOT).and(accept(MediaType.APPLICATION_JSON)), handler::removeById)
                .andRoute(GET(CUSTOMERS_ROOT).and(accept(MediaType.APPLICATION_JSON)), handler::retrieveAll)
                .andRoute(GET(CUSTOMERS_ID_ROOT).and(accept(MediaType.APPLICATION_JSON)), handler::getById)
                .filter((request, next) -> {
                    log.debug("Before invoking - Path: [{}], variables: [{}], query params: [{}], method: [{}]",
                            request.path(), request.pathVariables(), request.queryParams(), request.methodName());
                    return next.handle(request);
                });
    }
}
