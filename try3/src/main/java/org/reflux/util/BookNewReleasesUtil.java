package org.reflux.util;

import org.reflux.bookstore.document.Book;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

public class BookNewReleasesUtil {
    private static final Random RANDOM = new Random(System.currentTimeMillis());

    public static final List<Book> NEW_BOOKS = List.of(
            Book.builder().title("Spring Boot 3 Recipes").price(BigDecimal.valueOf(38.44)).year(2022).author("Marten Deinum").isbn("9781484227899").category(Book.Category.SPRING).build(),
            Book.builder().title("Spring WebFlux for Dummies").price(BigDecimal.valueOf(39.44)).year(2021).author("Iuliana Cosmina").isbn("9781484227888").category(Book.Category.SPRING).build(),
            Book.builder().title("Reactive Java Recipes").price(BigDecimal.valueOf(49.44)).year(2022).author("Iuliana Cosmina").isbn("97814842278944").category(Book.Category.JAVA).build(),
            Book.builder().title("JavaScript for the Backend Developer").price(BigDecimal.valueOf(51.44)).year(2020).author("James Crook").isbn("9781484227822").category(Book.Category.WEB).build(),
            Book.builder().title("Pro Spring 6").price(BigDecimal.valueOf(59.44)).year(2022).author("Iuliana Cosmina").isbn("9781484227893").category(Book.Category.SPRING).build(),
            Book.builder().title("Reactive Spring").price(BigDecimal.valueOf(25.44)).year(2020).author("Josh Long").isbn("9781484227111").category(Book.Category.SPRING).build(),
            Book.builder().title("Spring MVC and WebFlux").price(BigDecimal.valueOf(50.44)).year(2020).author("Marten Deinum & Iuliana Cosmina").isbn("9781484227222").category(Book.Category.WEB).build()
    );

    public static Book randomRelease() {
        return NEW_BOOKS.get(RANDOM.nextInt(NEW_BOOKS.size()));
    }

    public static final List<String> TECH_NEWS = List.of(
            "Apress merged with Springer.",
            "VMWare buys Pivotal for a ridiculous amount of money!",
            "Twitter was hacked!",
            "Amazon launches reactive API for DynamoDB.",
            "Java 17 will be released in September 2021.",
            "The JavaScript world is still 'The Wild Wild West'.",
            "Java modules, still a topic that developers frown upon."
    );

    public static String randomNews() {
        return TECH_NEWS.get(RANDOM.nextInt(TECH_NEWS.size()));
    }

}
