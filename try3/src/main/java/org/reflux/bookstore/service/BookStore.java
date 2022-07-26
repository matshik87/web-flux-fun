package org.reflux.bookstore.service;

import org.reflux.bookstore.criteria.BookSearchCriteria;
import org.reflux.bookstore.document.Book;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BookStore {
    Mono<Book> findBook(String id);

    Flux<Book> findBooksByCategory(String category);

    Flux<Book> findBooks(BookSearchCriteria searchCriteria);

//    Mono<List<Book>> findOrdersForAccountId(String accountId);
}
