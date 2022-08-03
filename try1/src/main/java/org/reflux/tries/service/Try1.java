package org.reflux.tries.service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public class Try1 {
    public static void main(String[] args) throws InterruptedException {
        StudentService studentService = new StudentService();
        String lookFor = "Anneton";
        List.of(new Student("Marko Polo", 5.0), new Student(lookFor, 4.5), new Student("Ktoś tam", 5.5)
                , new Student("Ja", 3.2)).forEach(studentService::add);


        studentService.findByName(lookFor).subscribe(student -> System.out.printf("Found: %s%n", student), System.err::println, () -> System.out.println("Koniec"));
        studentService.findByName("unknown").subscribe(student -> System.out.printf("Found: %s%n", student), System.err::println, () -> System.out.println("Koniec"));
        studentService.findAll()
                .flatMap(std -> Flux.just(std.getGpa()))
                .switchIfEmpty(Mono.just(4.0))
                .subscribe(student -> System.out.printf("Gpa: %s%n", student), System.err::println, () -> System.out.println("Koniec"));
        Thread.sleep(3500);
    }
}
