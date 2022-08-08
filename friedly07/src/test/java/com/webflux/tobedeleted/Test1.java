package com.webflux.tobedeleted;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
public class Test1 {
    public static void main(String[] args) throws InterruptedException {
        WebClient client = WebClient.create("https://jsonplaceholder.typicode.com/posts/1");
        Mono<ResponseEntity<PostModel>> postModelMono = client.get().accept(MediaType.APPLICATION_JSON).retrieve().toEntity(PostModel.class);

        postModelMono.subscribe(item -> log.info("Received: {}",item));
        Thread.sleep(25002);
        client = WebClient.create("https://jsonplaceholder.typicode.com/posts");
        client.get().accept(MediaType.APPLICATION_JSON).retrieve().bodyToFlux(PostModel.class)
                .subscribe(i -> log.info("Received: {}", i));

        Thread.sleep(4000);
    }
}
