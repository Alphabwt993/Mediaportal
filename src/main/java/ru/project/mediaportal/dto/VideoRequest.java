package ru.project.mediaportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record VideoRequest(
        @NotBlank(message = "Заголовок не может быть пустым")
        String title,

        @NotBlank(message = "URL не может быть пустым")
        String url,

        @NotNull(message = "Длительность обязательна")
        @Positive(message = "Длительность должна быть положительной")
        Integer duration
) {}
