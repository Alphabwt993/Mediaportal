package ru.project.mediaportal.dto;

public record VideoResponse(
        Long id,
        String title,
        String url,
        Integer duration
) {}
