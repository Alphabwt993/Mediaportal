package ru.project.mediaportal.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record PodcastRequest(
        @NotBlank(message = "Заголовок подкаста не может быть пустым")
        String title,

        @Valid // Эта аннотация заставит валидировать каждый эпизод внутри списка
        List<EpisodeRequest> episodes
) {}
