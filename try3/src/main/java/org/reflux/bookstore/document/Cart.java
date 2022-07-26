package org.reflux.bookstore.document;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Cart implements Serializable {
    private Map<Book, Integer> books = new HashMap<>();

    public Map<Book, Integer> getBooks() {
        return Collections.unmodifiableMap(books);
    }

    public void addBook(Book book) {
        books.putIfAbsent(book, 1);
        books.computeIfPresent(book, (entry, quantity) -> quantity + 1);
    }

    public void removeBook(Book book) {
        books.remove(book);
    }

    @Override
    public String toString() {
        ToStringBuilder builder = new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE);
        builder.append("books", this.books.keySet());
        return builder.build();
    }
}
