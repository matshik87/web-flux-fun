package org.reflux.tries.service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashSet;
import java.util.Set;

public class StudentService {
    private final Set<Student> students = new HashSet<>();

    public Mono<Student> findByName(String name) {
        return Mono.justOrEmpty(students.stream().filter(s -> s.getName().equals(name)).findFirst())
                .switchIfEmpty(Mono.error(new RuntimeException("dupo jerychońska")));
    }

    public Flux<Student> findAll() {
        return Flux.fromStream(students.stream());
    }

    public void add(Student student) {
        students.add(student);
    }
}
