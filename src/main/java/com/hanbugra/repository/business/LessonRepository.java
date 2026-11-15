package com.hanbugra.repository.business;

import com.hanbugra.entity.concretes.business.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {

    boolean existsByLessonNameEqualsIgnoreCase(String lessonName);

    Optional<Lesson> findByLessonNameIgnoreCase(String lessonName);

    Set<Lesson> findByLessonIdIn(Set<Long> lessonIds);

}
