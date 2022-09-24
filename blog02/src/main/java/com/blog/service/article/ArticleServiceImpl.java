package com.blog.service.article;

import com.blog.model.Article;
import com.blog.repository.ArticleRepository;
import com.blog.service.idgenerator.IdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class ArticleServiceImpl implements ArticleService {
    private final ArticleRepository repository;
    private final IdGenerator idGenerator;

    public ArticleServiceImpl(ArticleRepository repository, IdGenerator idGenerator) {
        this.repository = repository;
        this.idGenerator = idGenerator;
    }

    @Override
    public Article save(Article article) {
        if (StringUtils.isBlank(article.getId())) {
            article.setId(idGenerator.generate());
        }
        log.debug("Persisting article: {}", article);
        return repository.save(article);
    }

    @Override
    public Page<Article> getAll(Pageable pageable) {
        log.info("Retrieving multiple results");
        return repository.findAll(pageable);
    }

    @Override
    public Optional<Article> getByLink(String link) {
        log.debug("Find by link '{}'", link);
        return repository.findByLink(link);
    }

    @Override
    public Optional<Article> getById(String id) {
        log.debug("Retrieving by id: {}", id);
        return repository.findById(id);
    }

    @Override
    public void deleteById(String id) {
        log.debug("Removing by id: {}", id);
        repository.deleteById(id);
    }

    @Override
    public void deleteAll() {
        log.debug("Removing all");
        repository.deleteAll();
    }

    @Override
    public Page<Article> search(String query, Pageable pageable) {
        log.debug("Searching by: {}", query);
        return repository.findByTitleContainingAndBodyContaining(query, query, pageable);
    }
}
