package com.webflux.config;

import com.webflux.auth.filter.AuthorizationFilter;
import com.webflux.handler.auth.AuthorizationHandler;
import com.webflux.handler.customer.CustomerHandler;
import com.webflux.handler.user.UserHandler;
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
    private static final String AUTH_SIGNUP_ROOT = "/auth/signup";
    private static final String AUTH_LOGIN_ROOT = "/auth/login";

    @Bean
    RouterFunction<ServerResponse> customerEndpoint(CustomerHandler customerHandler, UserHandler userHandler,
                                                    AuthorizationHandler authorizationHandler,
                                                    AuthorizationFilter authorizationFilter) {
        return RouterFunctions.route(POST(CUSTOMERS_ROOT).and(accept(MediaType.APPLICATION_JSON)), customerHandler::createCustomer)
                .andRoute(PUT(CUSTOMERS_ID_ROOT).and(accept(MediaType.APPLICATION_JSON)), customerHandler::updateCustomer)
                .andRoute(DELETE(CUSTOMERS_ID_ROOT).and(accept(MediaType.APPLICATION_JSON)), customerHandler::removeById)
                .andRoute(GET(CUSTOMERS_ROOT).and(accept(MediaType.APPLICATION_JSON)), customerHandler::retrieveAll)
                .andRoute(GET(CUSTOMERS_ID_ROOT).and(accept(MediaType.APPLICATION_JSON)), customerHandler::getById)
                .andRoute(POST(AUTH_SIGNUP_ROOT).and(accept(MediaType.APPLICATION_JSON)), authorizationHandler::mfaSignUp)
                .andRoute(POST(AUTH_LOGIN_ROOT).and(accept(MediaType.APPLICATION_JSON)), authorizationHandler::mfaLogin)
                .andRoute(GET("/hello").and(accept(MediaType.APPLICATION_JSON)), userHandler::sayHi)
                .filter(authorizationFilter)
                .filter((request, next) -> {
                    log.debug("Before invoking - Path: [{}], variables: [{}], query params: [{}], method: [{}]",
                            request.path(), request.pathVariables(), request.queryParams(), request.methodName());
                    return next.handle(request);
                });
    }
}
