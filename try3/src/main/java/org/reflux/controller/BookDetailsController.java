package org.reflux.controller;

import lombok.extern.slf4j.Slf4j;
import org.reflux.bookstore.document.Book;
import org.reflux.bookstore.service.BookstoreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.reactive.function.client.WebClient;
import org.thymeleaf.spring5.context.webflux.IReactiveDataDriverContextVariable;
import org.thymeleaf.spring5.context.webflux.ReactiveDataDriverContextVariable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Controller
@Slf4j
public class BookDetailsController {
    private final BookstoreService bookstoreService;

    public BookDetailsController(BookstoreService bookstoreService) {
        this.bookstoreService = bookstoreService;
    }

    @ResponseBody
    @GetMapping("/book/id/{id}")
    Mono<Book> getBookById(@PathVariable String id) {
        log.debug("Retrieving book by id: {}", id);
        return bookstoreService.findBook(id);
    }

    @ResponseBody
    @GetMapping("/book/isbn/{isbn}")
    Mono<Book> getBookByIsbn(@PathVariable String isbn) {
        log.debug("Retrieving book by isbn: {}", isbn);
        return bookstoreService.findBook(isbn);
    }

    @GetMapping("/book/detail/{bookId}")
    String detail(@PathVariable String bookId, Model model) {
        WebClient webClient = WebClient.create("http://127.0.0.1:8080/book");
        Flux<Book> bookFlux = webClient.get()
                .uri(builder -> builder.path("/id/{id}").build(bookId))
                .retrieve()
                .bodyToMono(Book.class).flux();
        IReactiveDataDriverContextVariable dataVariable = new ReactiveDataDriverContextVariable(bookFlux, 1);
        model.addAttribute("books", dataVariable);
        return "book/detail";
    }
}
