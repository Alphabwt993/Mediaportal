package ru.project.mediaportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.project.mediaportal.entity.Podcast;

@Repository
public interface PodcastRepository extends JpaRepository<Podcast, Long> {
}
