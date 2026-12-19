package ru.project.mediaportal.controller;

import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.project.mediaportal.service.AnalyticsService;

import java.util.Set;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/top")
    public Set<ZSetOperations.TypedTuple<String>> getTop() {
        return analyticsService.getTop10();
    }
}
