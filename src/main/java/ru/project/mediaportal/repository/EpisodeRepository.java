package ru.project.mediaportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.project.mediaportal.entity.Episode;

@Repository
public interface EpisodeRepository extends JpaRepository<Episode, Long> {
}
