package ru.project.mediaportal.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.project.mediaportal.dto.VideoRequest;
import ru.project.mediaportal.dto.VideoResponse;
import ru.project.mediaportal.service.AnalyticsService;
import ru.project.mediaportal.service.VideoService;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
public class VideoController {
    private final VideoService videoService;
    private final AnalyticsService analyticsService;

    public VideoController(VideoService videoService, AnalyticsService analyticsService) {
        this.videoService = videoService;
        this.analyticsService = analyticsService;
    }

    @PostMapping
    public ResponseEntity<VideoResponse> create(@Valid @RequestBody VideoRequest request) {
        return new ResponseEntity<>(videoService.create(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VideoResponse> getById(@PathVariable Long id) {
        analyticsService.recordView("video", id);
        return ResponseEntity.ok(videoService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<VideoResponse>> getAll() {
        return ResponseEntity.ok(videoService.getAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<VideoResponse> update(@PathVariable Long id, @Valid @RequestBody VideoRequest request) {
        return ResponseEntity.ok(videoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        videoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
