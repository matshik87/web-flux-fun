package org.reflux.bookstore.criteria;

import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

@Getter
@Builder
public class BookSearchCriteria {
    private String title;
    private String category;

    public boolean isEmpty() {
        return StringUtils.isAllBlank(title, category);
    }
}
