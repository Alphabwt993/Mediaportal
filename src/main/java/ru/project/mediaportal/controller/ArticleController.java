package ru.project.mediaportal.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.project.mediaportal.dto.ArticleRequest;
import ru.project.mediaportal.dto.ArticleResponse;
import ru.project.mediaportal.service.AnalyticsService; // Добавлен импорт
import ru.project.mediaportal.service.ArticleService;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articleService;
    private final AnalyticsService analyticsService; // Добавлено поле

    // Обновлен конструктор для внедрения двух сервисов
    public ArticleController(ArticleService articleService, AnalyticsService analyticsService) {
        this.articleService = articleService;
        this.analyticsService = analyticsService;
    }

    @PostMapping
    public ResponseEntity<ArticleResponse> create(@Valid @RequestBody ArticleRequest request) {
        return new ResponseEntity<>(articleService.create(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ArticleResponse> getById(@PathVariable Long id) {
        // Теперь analyticsService доступен
        analyticsService.recordView("article", id);
        return ResponseEntity.ok(articleService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<ArticleResponse>> getAll() {
        return ResponseEntity.ok(articleService.getAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ArticleResponse> update(@PathVariable Long id, @Valid @RequestBody ArticleRequest request) {
        return ResponseEntity.ok(articleService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        articleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
