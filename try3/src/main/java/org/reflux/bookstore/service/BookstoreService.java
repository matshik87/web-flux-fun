package org.reflux.bookstore.service;

import org.reflux.bookstore.criteria.BookSearchCriteria;
import org.reflux.bookstore.document.Account;
import org.reflux.bookstore.document.Book;
import org.reflux.bookstore.document.Cart;
import org.reflux.bookstore.document.Order;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface BookstoreService {

    Flux<Book> findBooksByCategory(String category);

    Mono<Book> findBook(String id);

    Flux<Book> findRandomBooks();

    Mono<Order> findOrder(String id);

    Mono<Book> findBookByIsbn(String isbn);

    Mono<List<Order>> findOrdersForAccountId(String accountId);

    Flux<Book> findBooks(BookSearchCriteria bookSearchCriteria);

    Mono<Order> createOrder(Cart cart, Account account);

    Mono<Book> addBook(Book book);

    Mono<Void> deleteBook(String bookIsbn);

    Flux<Book> randomBookNews();

    Mono<Void> updateByIsbn(String isbn, Mono<Book> bookMono);

}
