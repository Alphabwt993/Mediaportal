package ru.project.mediaportal.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.project.mediaportal.dto.ArticleRequest;
import ru.project.mediaportal.dto.ArticleResponse;
import ru.project.mediaportal.entity.Article;
import ru.project.mediaportal.exception.ResourceNotFoundException;
import ru.project.mediaportal.repository.ArticleRepository;
import org.springframework.cache.annotation.Cacheable;

import java.util.List;

@Service
public class ArticleService {
    private final ArticleRepository articleRepository;

    // Внедрение зависимости через конструктор (требование задания)
    public ArticleService(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }

    @Transactional
    public ArticleResponse create(ArticleRequest request) {
        Article article = new Article();
        article.setTitle(request.title());
        article.setText(request.text());
        article.setAuthor(request.author());
        article.setPublicationDate(request.publicationDate());

        Article saved = articleRepository.save(article);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "articles", key = "#id")
    public ArticleResponse getById(Long id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Статья с ID " + id + " не найдена"));
        return mapToResponse(article);
    }

    @Transactional(readOnly = true)
    public List<ArticleResponse> getAll() {
        return articleRepository.findAll().stream().map(this::mapToResponse).toList();
    }

    @Transactional
    @CacheEvict(value = "articles", key = "#id")
    public ArticleResponse update(Long id, ArticleRequest request) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Статья с ID " + id + " не найдена"));

        article.setTitle(request.title());
        article.setText(request.text());
        article.setAuthor(request.author());
        article.setPublicationDate(request.publicationDate());

        return mapToResponse(articleRepository.save(article));
    }

    @Transactional
    @CacheEvict(value = "articles", key = "#id")
    public void delete(Long id) {
        if (!articleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Статья с ID " + id + " не найдена");
        }
        articleRepository.deleteById(id);
    }

    // Вспомогательный метод для преобразования Entity в DTO
    private ArticleResponse mapToResponse(Article article) {
        return new ArticleResponse(
                article.getId(),
                article.getTitle(),
                article.getText(),
                article.getAuthor(),
                article.getPublicationDate()
        );
    }
}
