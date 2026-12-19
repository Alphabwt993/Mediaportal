package ru.project.mediaportal.dto;

public record EpisodeResponse(
        Long id,
        Integer number,
        String title,
        String audioUrl,
        Integer duration
) {}
