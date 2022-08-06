package com.webflux.service.customer;

import com.webflux.model.Customer;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CustomerService {
    Mono<Customer> create(Customer customer);

    Mono<Customer> update(Customer customer);

    Mono<Void> remove(String customerId);

    Mono<Customer> findById(String customerId);

    Flux<Customer> findAll();
}
