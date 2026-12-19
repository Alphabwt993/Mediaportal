package ru.project.mediaportal.dto;

import java.time.LocalDateTime;

public record ArticleResponse(
        Long id,
        String title,
        String text,
        String author,
        LocalDateTime publicationDate
) {}
