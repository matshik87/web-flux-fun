package org.reflux.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.thymeleaf.spring5.context.webflux.IReactiveDataDriverContextVariable;
import org.thymeleaf.spring5.context.webflux.ReactiveDataDriverContextVariable;
import reactor.core.publisher.Flux;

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

    @GetMapping(path = {"/", "index.htm"})
    String index(final Model model) {
        log.debug("Responding with string");
        Flux<String> flux = getBeansFlux().delayElements(Duration.ofMillis(200));
        IReactiveDataDriverContextVariable dataDriver = new ReactiveDataDriverContextVariable(flux, 10);
        model.addAttribute("beans", dataDriver);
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
}
