package ru.project.mediaportal.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.project.mediaportal.dto.VideoRequest;
import ru.project.mediaportal.dto.VideoResponse;
import ru.project.mediaportal.entity.Video;
import ru.project.mediaportal.exception.ResourceNotFoundException;
import ru.project.mediaportal.repository.VideoRepository;

import java.util.List;

@Service
public class VideoService {
    private final VideoRepository videoRepository;

    public VideoService(VideoRepository videoRepository) {
        this.videoRepository = videoRepository;
    }

    @Transactional
    public VideoResponse create(VideoRequest request) {
        Video video = new Video();
        video.setTitle(request.title());
        video.setUrl(request.url());
        video.setDuration(request.duration());
        return mapToResponse(videoRepository.save(video));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "articles", key = "#id")
    public VideoResponse getById(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Видео с ID " + id + " не найдено"));
        return mapToResponse(video);
    }

    @Transactional(readOnly = true)
    public List<VideoResponse> getAll() {
        return videoRepository.findAll().stream().map(this::mapToResponse).toList();
    }

    @Transactional
    @CacheEvict(value = "articles", key = "#id")
    public VideoResponse update(Long id, VideoRequest request) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Видео с ID " + id + " не найдено"));
        video.setTitle(request.title());
        video.setUrl(request.url());
        video.setDuration(request.duration());
        return mapToResponse(videoRepository.save(video));
    }

    @Transactional
    @CacheEvict(value = "articles", key = "#id")
    public void delete(Long id) {
        if (!videoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Видео с ID " + id + " не найдено");
        }
        videoRepository.deleteById(id);
    }

    private VideoResponse mapToResponse(Video video) {
        return new VideoResponse(video.getId(), video.getTitle(), video.getUrl(), video.getDuration());
    }
}
