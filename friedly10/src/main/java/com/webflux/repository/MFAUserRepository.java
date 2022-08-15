package com.webflux.repository;

import com.webflux.model.MFAUser;
import com.webflux.model.User;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface MFAUserRepository extends ReactiveMongoRepository<MFAUser, String> {
    @Query("{email: ?0}")
    Mono<MFAUser> findByEmail(String email);
}
