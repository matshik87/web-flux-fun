package org.reflux.bookstore.repository;

import org.reflux.bookstore.document.Book;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.query.Query;
import reactor.core.publisher.Flux;

public interface CustomBookRepository {
    Flux<Book> findRandom(Pageable pageable);

    Flux<Book> findAll(Query query);
}
