package org.reflux.controller;

import lombok.extern.slf4j.Slf4j;
import org.reflux.bookstore.criteria.BookSearchCriteria;
import org.reflux.bookstore.document.Book;
import org.reflux.bookstore.service.BookstoreService;
import org.reflux.util.BookNewReleasesUtil;
import org.reflux.util.ServiceProblems;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.reactive.function.client.WebClient;
import org.thymeleaf.spring5.context.webflux.IReactiveDataDriverContextVariable;
import org.thymeleaf.spring5.context.webflux.IReactiveSSEDataDriverContextVariable;
import org.thymeleaf.spring5.context.webflux.ReactiveDataDriverContextVariable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

import static org.reflux.bookstore.document.Book.Category.JAVA;
import static org.reflux.bookstore.document.Book.Category.SPRING;
import static org.reflux.bookstore.document.Book.Category.WEB;

@Slf4j
@Controller
public class BookSearchController {

    private BookstoreService bookstoreService;

    @ModelAttribute("categories")
    public List<String> getCategories() {
        return List.of(WEB, SPRING, JAVA);
    }

    @ModelAttribute
    public BookSearchCriteria criteria() {
        return new BookSearchCriteria();
    }

    @GetMapping(path = "/book/search")
    public String load() {
        return "book/search";
    }

    @GetMapping(value = "/book/new", produces = {MediaType.TEXT_EVENT_STREAM_VALUE})
    String newBook(final Model model) {
        Flux<Book> newRelease = Flux.interval(Duration.ofSeconds(3)).map(delay -> BookNewReleasesUtil.randomRelease());
        final IReactiveSSEDataDriverContextVariable dataDriver = new ReactiveDataDriverContextVariable(newRelease, 1);
        model.addAttribute("newBooks", dataDriver);
        return "book/search :: #newBooks";
    }

    @GetMapping(value = "/book/new", produces = {MediaType.TEXT_EVENT_STREAM_VALUE})
    String newBooks(Model model) {
        WebClient webClient = WebClient.builder()
                .baseUrl("http://127.0.0.1:8080/randomBookNews")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_EVENT_STREAM_VALUE)
                .defaultCookie("InternalCookie", "all")
                .build();
        Flux<Book> newReleases = webClient.get()
                .uri("/")
                .retrieve()
                .onStatus(HttpStatus::is4xxClientError, response ->
                        Mono.error(response.statusCode() == HttpStatus.UNAUTHORIZED ?
                                new ServiceProblems.ServiceDeniedException("You shall not pass!")
                                : new ServiceProblems.ServiceDeniedException("Well... this is unfortunate!"))
                )
                .onStatus(HttpStatus::is5xxServerError, response ->
                        Mono.error(response.statusCode() == HttpStatus.INTERNAL_SERVER_ERROR ?
                                new ServiceProblems.ServiceDownException("This is SpartAAAAAAA!")
                                : new ServiceProblems.ServiceDownException("Well.. this is a mistery!"))
                ).bodyToFlux(Book.class);

        IReactiveDataDriverContextVariable dataVaraible = new ReactiveDataDriverContextVariable(newReleases, 1, "newBooks");
        model.addAttribute("newBooks", dataVaraible);
        return "book/search :: #newBooks";
    }
}
