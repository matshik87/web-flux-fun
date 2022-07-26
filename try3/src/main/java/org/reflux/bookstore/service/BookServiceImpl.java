package org.reflux.bookstore.service;

import lombok.extern.slf4j.Slf4j;
import org.reflux.bookstore.criteria.BookSearchCriteria;
import org.reflux.bookstore.document.Account;
import org.reflux.bookstore.document.Book;
import org.reflux.bookstore.document.Cart;
import org.reflux.bookstore.document.Order;
import org.reflux.bookstore.document.OrderDetail;
import org.reflux.bookstore.repository.AccountRepository;
import org.reflux.bookstore.repository.BookRepository;
import org.reflux.bookstore.repository.CustomBookRepository;
import org.reflux.util.BookNewReleasesUtil;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class BookServiceImpl implements BookStore {
    private static final int RANDOM_BOOKS = 2;
    private final BookRepository bookRepository;
    private final CustomBookRepository customBookRepository;
    private final AccountRepository accountRepository;
    private final OrderIdGenerator orderIdGenerator;

    public BookServiceImpl(BookRepository bookRepository, CustomBookRepository customBookRepository,
                           AccountRepository accountRepository, OrderIdGenerator orderIdGenerator) {
        this.bookRepository = bookRepository;
        this.customBookRepository = customBookRepository;
        this.accountRepository = accountRepository;
        this.orderIdGenerator = orderIdGenerator;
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

    @Override
    public Flux<Book> findRandomBooks() {
        return customBookRepository.findRandom(PageRequest.of(0, RANDOM_BOOKS));
    }

    @Override
    public Mono<Order> findOrder(String id) {
        // TODO not sure if this is needed anymore
        return null;
    }

    @Override
    public Mono<Book> findBookByIsbn(String isbn) {
        log.info("Finding book by isbn: {}", isbn);
        return bookRepository.findByIsbn(isbn);
    }

    @Override
    public Mono<List<Order>> findOrdersForAccountId(String accountId) {
        log.debug("Obtaining orders by accountId: {}", accountId);
        return accountRepository.findById(accountId).map(Account::getOrders);
    }

    @Override
    public Mono<Order> createOrder(Cart cart, Account account) {
        List<OrderDetail> orderDetails = cart.getBooks().entrySet().stream()
                .map(entry -> OrderDetail.builder().book(entry.getKey()).quantity(entry.getValue()).build())
                .collect(Collectors.toList());
        var order = Order.builder().id(orderIdGenerator.generate())
                .orderDate(new Date())
                .account(account).orderDetails(orderDetails).build();
        return Mono.just(order);
    }

    @Override
    public Mono<Book> addBook(Book book) {
        return bookRepository.save(book);
    }

    @Override
    public Mono<Void> deleteBook(String bookIsbn) {
        return bookRepository.findByIsbn(bookIsbn).doOnNext(bookRepository::delete).then(Mono.empty());
    }

    @Override
    public Flux<Book> randomBookNews() {
        return Flux.interval(Duration.ofSeconds(5)).map(delay -> BookNewReleasesUtil.randomRelease());
    }

    @Override
    public Mono<Void> updateByIsbn(String isbn, Mono<Book> bookMono) {
        return bookRepository.findByIsbn(isbn).doOnNext(entry -> {
            bookMono.doOnNext(updated -> {
                entry.setAuthor(updated.getAuthor());
                entry.setCategory(updated.getCategory());
                entry.setDescription(updated.getDescription());
                entry.setPrice(updated.getPrice());
                entry.setTitle(updated.getTitle());
                entry.setYear(updated.getYear());
            });
        }).then(Mono.empty());
    }
}
