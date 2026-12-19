package ru.project.mediaportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.project.mediaportal.entity.Article;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
}
