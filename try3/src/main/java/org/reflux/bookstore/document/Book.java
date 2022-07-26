package org.reflux.bookstore.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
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
