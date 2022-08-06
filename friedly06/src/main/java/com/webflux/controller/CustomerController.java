package com.webflux.controller;

import com.webflux.model.Customer;
import com.webflux.service.customer.CustomerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Objects;

@Slf4j
//@RestController
//@RequestMapping(value = "/customers", consumes = {MediaType.APPLICATION_JSON_VALUE}, produces = {MediaType.APPLICATION_JSON_VALUE})
public class CustomerController {
    private final CustomerService service;

    @Autowired
    public CustomerController(CustomerService service) {
        this.service = service;
    }

//    @GetMapping("/{id}")
    Mono<ResponseEntity<Customer>> getById(@PathVariable String id) {
        log.info("Obtaining a customer by id: {}", id);
        return service.findById(id)
                .flatMap(customer -> Mono.just(ResponseEntity.ok(customer)))
                .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()));
    }

//    @GetMapping
    Flux<Customer> retrieveAll() {
        log.info("Retrieve all users");
        return service.findAll();
    }

//    @PostMapping
    Mono<ResponseEntity<Customer>> createCustomer(@RequestBody Customer customer) {
        log.info("Creating a customer: {}", customer);
        return service.create(customer).map(ResponseEntity::ok);
    }

//    @PutMapping("/{id}")
    Mono<ResponseEntity<Customer>> createCustomer(@PathVariable String id, @RequestBody Customer customer) {
        log.info("Updating a customer identified by id: {}", id);
        return service.findById(id)
                .filter(existingCustomer -> existingCustomer.getCustomerId().equals(customer.getCustomerId()))
                .flatMap(existingCustomer -> service.update(customer))
                .flatMap(result -> Mono.just(ResponseEntity.ok(result)))
                .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()));
    }

//    @DeleteMapping("/{id}")
    Mono<Void> removeById(@PathVariable String id) {
        log.info("Deleting a customer by id: {}", id);
        return service.remove(id);
    }
}
