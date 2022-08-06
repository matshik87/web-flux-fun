package org.reflux.tries;

import reactor.core.publisher.Mono;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

public class Tries2 {
    public static void main(String[] args) throws InterruptedException {
        HttpClient httpClient = HttpClient.newBuilder().build();
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://jsonplaceholder.typicode.com/todos/1")).GET().build();
        CompletableFuture<String> future = httpClient
                .sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .thenApplyAsync(HttpResponse::body);
        Mono.fromFuture(future).subscribe(System.out::println, System.err::println, () -> System.out.println("Koniec"));
        Thread.sleep(1500);
        System.out.println("Done");
    }
}
