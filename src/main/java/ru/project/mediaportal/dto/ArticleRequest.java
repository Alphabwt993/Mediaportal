package ru.project.mediaportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record ArticleRequest(
        @NotBlank(message = "Заголовок не может быть пустым")
        String title,

        @NotBlank(message = "Текст не может быть пустым")
        String text,

        @NotBlank(message = "Автор не может быть пустым")
        String author,

        @NotNull(message = "Дата публикации обязательна")
        LocalDateTime publicationDate
) {}
