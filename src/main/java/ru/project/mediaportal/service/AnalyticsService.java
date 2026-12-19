package ru.project.mediaportal.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class AnalyticsService {

    private static final String KEY = "popular_content";
    private final StringRedisTemplate redisTemplate;

    public AnalyticsService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // Вызывать этот метод при каждом GET запросе контента
    public void recordView(String contentType, Long id) {
        String member = contentType + ":" + id; // Например, "article:1"
        redisTemplate.opsForZSet().incrementScore(KEY, member, 1);
    }

    // Получить топ-10
    public Set<ZSetOperations.TypedTuple<String>> getTop10() {
        return redisTemplate.opsForZSet().reverseRangeWithScores(KEY, 0, 9);
    }
}
