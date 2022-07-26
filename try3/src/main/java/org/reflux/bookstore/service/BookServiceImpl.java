package org.reflux.bookstore.service;

import lombok.extern.slf4j.Slf4j;
import org.reflux.bookstore.criteria.BookSearchCriteria;
import org.reflux.bookstore.document.Book;
import org.reflux.bookstore.repository.BookRepository;
import org.springframework.data.domain.Example;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@Transactional
public class BookServiceImpl implements BookStore {
    private final BookRepository bookRepository;

    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public Mono<Book> findBook(String id) {
        log.debug("Looking for a book by id: {}", id);
        return bookRepository.findById(id);
    }

    @Override
    public Flux<Book> findBooksByCategory(String category) {
        log.debug("Find books by category: [{}]", category);
        return bookRepository.findByCategory(category);
    }

    @Override
    public Flux<Book> findBooks(BookSearchCriteria searchCriteria) {
        log.debug("Find books by criteria");
        return bookRepository.findAll(createQuery(searchCriteria));
    }

    Example<Book> createQuery(BookSearchCriteria searchCriteria) {
        return Example.of(Book.builder().category(searchCriteria.getCategory()).title(searchCriteria.getTitle()).build());
    }

//    @Override
//    public Mono<List<Book>> findOrdersForAccountId(String accountId) {
//        return book;
//    }
}
