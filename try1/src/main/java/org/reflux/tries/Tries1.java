package org.reflux.tries;

import reactor.core.publisher.Mono;

public class Tries1 {
    public static void main(String[] args) {
        Mono.error(new RuntimeException()).onErrorReturn("si").subscribe(System.out::println);
        System.out.println("Done");
    }
}
