package ru.project.mediaportal.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.project.mediaportal.dto.ArticleRequest;
import ru.project.mediaportal.dto.ArticleResponse;
import ru.project.mediaportal.entity.Article;
import ru.project.mediaportal.exception.ResourceNotFoundException;
import ru.project.mediaportal.repository.ArticleRepository;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    @Mock
    private ArticleRepository articleRepository;

    @InjectMocks
    private ArticleService articleService;

    @Test
    void create_ShouldSaveAndReturnArticle() {
        // 1. Подготовка (Given)
        ArticleRequest request = new ArticleRequest("Title", "Text", "Author", LocalDateTime.now());
        Article savedArticle = new Article();
        savedArticle.setId(1L);
        savedArticle.setTitle("Title");

        // Говорим моку: когда вызовут save, верни savedArticle
        when(articleRepository.save(any(Article.class))).thenReturn(savedArticle);

        // 2. Действие (When)
        ArticleResponse response = articleService.create(request);

        // 3. Проверка (Then)
        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Title", response.title());
        verify(articleRepository, times(1)).save(any(Article.class));
    }

    @Test
    void getById_WhenNotFound_ShouldThrowException() {
        // Подготовка: говорим моку, что статьи с ID 99 нет
        when(articleRepository.findById(99L)).thenReturn(Optional.empty());

        // Действие и Проверка: ожидаем исключение
        assertThrows(ResourceNotFoundException.class, () -> {
            articleService.getById(99L);
        });
    }
}
