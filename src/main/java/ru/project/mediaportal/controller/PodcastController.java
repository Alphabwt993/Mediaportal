package ru.project.mediaportal.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.project.mediaportal.dto.PodcastRequest;
import ru.project.mediaportal.dto.PodcastResponse;
import ru.project.mediaportal.service.AnalyticsService;
import ru.project.mediaportal.service.PodcastService;

import java.util.List;

@RestController
@RequestMapping("/api/podcasts")
public class PodcastController {
    private final PodcastService podcastService;
    private final AnalyticsService analyticsService;

    public PodcastController(PodcastService podcastService, AnalyticsService analyticsService) {
        this.podcastService = podcastService;
        this.analyticsService = analyticsService;
    }

    @PostMapping
    public ResponseEntity<PodcastResponse> create(@Valid @RequestBody PodcastRequest request) {
        return new ResponseEntity<>(podcastService.create(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PodcastResponse> getById(@PathVariable Long id) {
        analyticsService.recordView("podcast", id);
        return ResponseEntity.ok(podcastService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<PodcastResponse>> getAll() {
        return ResponseEntity.ok(podcastService.getAll());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        podcastService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
