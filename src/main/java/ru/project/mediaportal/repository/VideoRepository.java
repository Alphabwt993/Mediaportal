package ru.project.mediaportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.project.mediaportal.entity.Video;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {
}
