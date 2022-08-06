package org.reflux.tries;

import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class TriesFlux1 {
    public static void main(String[] args) throws InterruptedException {
        HttpClient httpClient = HttpClient.newBuilder().build();

        Flux.range(1, 15)
                .flatMap(value -> Mono.just(HttpRequest.newBuilder(URI.create("https://jsonplaceholder.typicode.com/todos/" + value)).GET().build()))
                .flatMap(request -> Mono.just(httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                        .thenApplyAsync(HttpResponse::body)))
                .flatMap(result -> Mono.fromFuture(result).onErrorReturn("dupa"))
                .subscribe(System.out::println, System.err::println, () -> System.out.println("Koniec"));
        Thread.sleep(3500);
        System.out.println("Done");
    }
}
