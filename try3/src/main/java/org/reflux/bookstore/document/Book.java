package org.reflux.bookstore.document;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Builder
@Document("books")
public class Book implements Serializable {
    public static class Category {
        public static final String SPRING = "Spring";
        public static final String JAVA = "Java";
        public static final String WEB = "Web";
    }

    @Id
    private String id;
    private String title;
    private String description;
    private BigDecimal price;
    private Integer year;
    private String author;
    @Indexed(unique = true)
    private String isbn;
    private String category;
}
