package org.reflux.bookstore.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Transient;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDetail implements Serializable {
    private String bookId;
    @Transient
    private Book book;
    @Builder.Default
    private int quantity = 1;

    public BigDecimal getPrice() {
        if (book != null) {
            return book.getPrice().multiply(BigDecimal.valueOf(quantity));
        }
        return BigDecimal.ZERO;
    }
}
