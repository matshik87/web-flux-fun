package org.reflux.bookstore.criteria;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BookSearchCriteria {
    private String title;
    private String category;
}
