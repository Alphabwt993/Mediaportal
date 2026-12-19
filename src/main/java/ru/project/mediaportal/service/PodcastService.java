package ru.project.mediaportal.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.project.mediaportal.dto.*;
import ru.project.mediaportal.entity.Episode;
import ru.project.mediaportal.entity.Podcast;
import ru.project.mediaportal.exception.ResourceNotFoundException;
import ru.project.mediaportal.repository.PodcastRepository;

import java.util.List;

@Service
public class PodcastService {
    private final PodcastRepository podcastRepository;

    public PodcastService(PodcastRepository podcastRepository) {
        this.podcastRepository = podcastRepository;
    }

    @Transactional
    public PodcastResponse create(PodcastRequest request) {
        Podcast podcast = new Podcast();
        podcast.setTitle(request.title());

        if (request.episodes() != null) {
            for (EpisodeRequest epReq : request.episodes()) {
                Episode episode = new Episode();
                episode.setNumber(epReq.number());
                episode.setTitle(epReq.title());
                episode.setAudioUrl(epReq.audioUrl());
                episode.setDuration(epReq.duration());
                podcast.addEpisode(episode); // Связываем эпизод с подкастом
            }
        }

        Podcast saved = podcastRepository.save(podcast);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "articles", key = "#id")
    public PodcastResponse getById(Long id) {
        Podcast podcast = podcastRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Подкаст с ID " + id + " не найден"));
        return mapToResponse(podcast);
    }

    @Transactional(readOnly = true)
    public List<PodcastResponse> getAll() {
        return podcastRepository.findAll().stream().map(this::mapToResponse).toList();
    }

    @Transactional
    @CacheEvict(value = "articles", key = "#id")
    public void delete(Long id) {
        if (!podcastRepository.existsById(id)) {
            throw new ResourceNotFoundException("Подкаст с ID " + id + " не найден");
        }
        podcastRepository.deleteById(id);
    }

    private PodcastResponse mapToResponse(Podcast podcast) {
        List<EpisodeResponse> episodeResponses = podcast.getEpisodes().stream()
                .map(ep -> new EpisodeResponse(
                        ep.getId(), ep.getNumber(), ep.getTitle(), ep.getAudioUrl(), ep.getDuration()
                )).toList();

        return new PodcastResponse(podcast.getId(), podcast.getTitle(), episodeResponses);
    }
}
