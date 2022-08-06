package org.reflux.bookstore.criteria;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

@Getter
@Builder
public class BookSearchCriteria {
    public BookSearchCriteria() {
    }

    public BookSearchCriteria(String title, String category) {
        this.title = title;
        this.category = category;
    }

    private String title;
    private String category;

    public boolean isEmpty() {
        return StringUtils.isAllBlank(title, category);
    }
}
