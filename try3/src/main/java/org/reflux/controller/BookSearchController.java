package org.reflux.controller;

import lombok.extern.slf4j.Slf4j;
import org.reflux.bookstore.document.Book;
import org.reflux.bookstore.service.BookstoreService;
import org.reflux.util.BookNewReleasesUtil;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.thymeleaf.spring5.context.webflux.IReactiveSSEDataDriverContextVariable;
import org.thymeleaf.spring5.context.webflux.ReactiveDataDriverContextVariable;
import reactor.core.publisher.Flux;

import java.time.Duration;

@Slf4j
@Controller
public class BookSearchController {

    private BookstoreService bookstoreService;
    @GetMapping(value = "/book/new", produces = {MediaType.TEXT_EVENT_STREAM_VALUE})
    String newBook(final Model model) {
        Flux<Book> newRelease = Flux.interval(Duration.ofSeconds(3)).map(delay -> BookNewReleasesUtil.randomRelease());
        final IReactiveSSEDataDriverContextVariable dataDriver = new ReactiveDataDriverContextVariable(newRelease, 1);
        model.addAttribute("newBooks", dataDriver);
        return "book/search :: #newBooks";
    }
}
