package org.reflux.controller;

import lombok.extern.slf4j.Slf4j;
import org.reflux.util.ServiceProblems;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.reactive.function.client.WebClient;
import org.thymeleaf.spring5.context.webflux.IReactiveSSEDataDriverContextVariable;
import org.thymeleaf.spring5.context.webflux.ReactiveDataDriverContextVariable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Arrays;
import java.util.stream.Stream;

@Slf4j
@Controller
public class IndexController {
    private final ApplicationContext applicationContext;

    public IndexController(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    private static final WebClient webClient = WebClient.create("http://localhost:3000/techNews");

    @GetMapping(path = {"/", "index.htm"})
    public String index() {
        return "index";
    }

    @ResponseBody
    @GetMapping(value = "/beans", produces = {MediaType.TEXT_EVENT_STREAM_VALUE})
    Flux<String> getBeanNames() {
        return getBeansFlux().delayElements(Duration.ofMillis(200));
    }

    private Flux<String> getBeansFlux() {
        log.debug("Building a flux with bean names");
        Stream<String> beanStream = Arrays.stream(applicationContext.getBeanDefinitionNames()).sorted();
        return Flux.fromStream(beanStream);
    }

    @GetMapping(value = "/tech/news", produces = {MediaType.TEXT_EVENT_STREAM_VALUE})
    public String techNews(Model model) {
        Flux<String> newReleases = webClient.get().uri("/")
                .retrieve()
                .onStatus(HttpStatus::is4xxClientError, response ->
                        Mono.error( response.statusCode() == HttpStatus.UNAUTHORIZED
                                ? new ServiceProblems.ServiceDeniedException("You shall not pass!")
                                : new ServiceProblems.ServiceDeniedException("Well.. this is unfortunate!"))
                )
                .onStatus(HttpStatus::is5xxServerError, response ->
                        Mono.error(response.statusCode() == HttpStatus.INTERNAL_SERVER_ERROR
                                ? new ServiceProblems.ServiceDownException("This is SpartAAA!!")
                                : new ServiceProblems.ServiceDownException("Well.. this is a mystery!"))
                )
                .bodyToFlux(String.class);

        final IReactiveSSEDataDriverContextVariable dataDriver =
                new ReactiveDataDriverContextVariable(newReleases, 1, "techNews");

        model.addAttribute("techNews", dataDriver);
        return "book/search :: #techNews";
    }
}
