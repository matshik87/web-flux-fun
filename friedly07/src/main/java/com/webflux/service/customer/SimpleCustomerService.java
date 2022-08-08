package com.webflux.service.customer;

import com.webflux.model.Customer;
import com.webflux.repository.CustomerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Objects;

@Service("customerService")
@Slf4j
public class SimpleCustomerService implements CustomerService {
    private final CustomerRepository repository;

    @Autowired
    public SimpleCustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<Customer> create(Customer customer) {
        customerInstanceIsRequired(customer);
        log.debug("Creating customer: {}", customer);
        return repository.save(customer);
    }

    @Override
    public Mono<Customer> update(Customer customer) {
        customerInstanceIsRequired(customer);
        log.debug("Updating customer: {}", customer);
        return repository.save(customer);
    }

    @Override
    public Mono<Void> remove(String customerId) {
        log.debug("Removing customer identified by: {}", customerId);
        return repository.deleteById(customerId);
    }

    @Override
    public Mono<Customer> findById(String customerId) {
        log.debug("Searching for a customer identified by {}", customerId);
        return repository.findById(customerId);
    }

    @Override
    public Flux<Customer> findAll() {
        log.debug("Retrieving all customers");
        return repository.findAll();
    }

    private void customerInstanceIsRequired(Customer customer) {
        Objects.requireNonNull(customer, "Populated customer is required");
    }
}
