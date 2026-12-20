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
    @CacheEvict(value = "podcasts", allEntries = true)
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
                podcast.addEpisode(episode);
            }
        }

        Podcast saved = podcastRepository.saveAndFlush(podcast);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "podcasts", key = "#id")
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
    @CacheEvict(value = "podcasts", key = "#id")
    public void delete(Long id) {
        if (!podcastRepository.existsById(id)) {
            throw new ResourceNotFoundException("Подкаст с ID " + id + " не найден");
        }
        podcastRepository.deleteById(id);
    }

    @Transactional
    @CacheEvict(value = "podcasts", key = "#podcastId")
    public EpisodeResponse addEpisode(Long podcastId, EpisodeRequest request) {
        Podcast podcast = podcastRepository.findById(podcastId)
                .orElseThrow(() -> new ResourceNotFoundException("Подкаст с ID " + podcastId + " не найден"));

        Episode episode = new Episode();
        episode.setNumber(request.number());
        episode.setTitle(request.title());
        episode.setAudioUrl(request.audioUrl());
        episode.setDuration(request.duration());
        podcast.addEpisode(episode);

        podcastRepository.saveAndFlush(podcast);

        return new EpisodeResponse(
                episode.getId(), episode.getNumber(), episode.getTitle(),
                episode.getAudioUrl(), episode.getDuration()
        );
    }

    @Transactional
    @CacheEvict(value = "podcasts", key = "#id")
    public PodcastResponse update(Long id, PodcastRequest request) {
        Podcast podcast = podcastRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Подкаст с ID " + id + " не найден"));

        podcast.setTitle(request.title());

        if (request.episodes() != null) {
            podcast.getEpisodes().clear();
            for (EpisodeRequest epReq : request.episodes()) {
                Episode episode = new Episode();
                episode.setNumber(epReq.number());
                episode.setTitle(epReq.title());
                episode.setAudioUrl(epReq.audioUrl());
                episode.setDuration(epReq.duration());
                podcast.addEpisode(episode);
            }
        }

        Podcast saved = podcastRepository.saveAndFlush(podcast);
        return mapToResponse(saved);
    }

    private PodcastResponse mapToResponse(Podcast podcast) {
        List<EpisodeResponse> episodeResponses = podcast.getEpisodes().stream()
                .map(ep -> new EpisodeResponse(
                        ep.getId(), ep.getNumber(), ep.getTitle(), ep.getAudioUrl(), ep.getDuration()
                )).toList();

        return new PodcastResponse(podcast.getId(), podcast.getTitle(), episodeResponses);
    }
}
