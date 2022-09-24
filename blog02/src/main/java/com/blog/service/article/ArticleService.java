package com.blog.service.article;

import com.blog.model.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ArticleService {
    Article save(Article article);
    Page<Article> getAll(Pageable pageable);
    Optional<Article> getByLink(String link);
    Optional<Article> getById(String id);
    void deleteById(String id);
    void deleteAll();
    Page<Article> search(String query, Pageable pageable);
}
