package org.reflux.bookstore.repository;

import org.reflux.bookstore.document.Account;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface AccountRepository extends ReactiveMongoRepository<Account, String> {
    Mono<Account> findByUsername(String username);

    @Query(value = "{'username': ?0  }", fields = "{'username': 1, 'password' :1, 'roles': 1 }")
    Mono<Account> findLightByUsername(String username);
}
