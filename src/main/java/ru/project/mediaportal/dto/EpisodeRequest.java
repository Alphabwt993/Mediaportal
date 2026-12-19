package ru.project.mediaportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EpisodeRequest(
        @NotNull(message = "Номер эпизода обязателен")
        @Positive(message = "Номер должен быть больше нуля")
        Integer number,

        @NotBlank(message = "Заголовок эпизода не может быть пустым")
        String title,

        @NotBlank(message = "URL аудиофайла не может быть пустым")
        String audioUrl,

        @NotNull(message = "Длительность обязательна")
        @Positive(message = "Длительность должна быть положительной")
        Integer duration
) {}
