package com.webflux.handler.customer;

import com.webflux.model.Customer;
import com.webflux.model.validator.CustomerValidator;
import com.webflux.service.customer.CustomerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class CustomerHandler {
    private static final MediaType CONTENT_TYPE = MediaType.APPLICATION_JSON;
    private static final String ID_NAME = "id";
    private final CustomerService service;
    private final CustomerValidator validator;

    @Autowired
    public CustomerHandler(CustomerService service, CustomerValidator validator) {
        this.service = service;
        this.validator = validator;
    }

    public Mono<ServerResponse> getById(ServerRequest request) {
        String id = request.pathVariable(ID_NAME);
        log.info("Obtaining a customer by id: {}", id);
        return service.findById(id)
                .flatMap(customer -> ServerResponse.ok().contentType(CONTENT_TYPE).bodyValue(customer))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> retrieveAll(ServerRequest request) {
        log.info("Retrieve all users");
        return ServerResponse.ok().contentType(CONTENT_TYPE).body(service.findAll(), Customer.class);
    }

    public Mono<ServerResponse> createCustomer(ServerRequest request) {
        return request.bodyToMono(Customer.class)
                .flatMap(validator::validate)
                .map(customer -> {
                    log.info("Creating a customer: {}", customer);
                    return customer;
                })
                .flatMap(service::create)
                .flatMap(customer -> ServerResponse.ok().contentType(CONTENT_TYPE).bodyValue(customer))
                .onErrorResume(err -> ServerResponse.badRequest().bodyValue(err.toString()));
    }

    public Mono<ServerResponse> updateCustomer(ServerRequest request) {
        String id = request.pathVariable(ID_NAME);
        log.info("Updating a customer identified by id: {}", id);
        return service.findById(id)
                .zipWith(request.bodyToMono(Customer.class))
                .filter(tuple -> tuple.getT1().getCustomerId().equals(tuple.getT2().getCustomerId()))
                .flatMap(tuple -> Mono.just(tuple.getT2()))
                .flatMap(validator::validate)
                .flatMap(service::update)
                .flatMap(customer -> ServerResponse.ok().contentType(CONTENT_TYPE).bodyValue(customer))
                .onErrorResume(err -> ServerResponse.badRequest().bodyValue(err.toString()))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> removeById(ServerRequest request) {
        String id = request.pathVariable(ID_NAME);
        log.info("Deleting a customer by id: {}", id);
        return service.remove(id)
                .flatMap(sth -> ServerResponse.ok().contentType(CONTENT_TYPE).build());
    }
}
