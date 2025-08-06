package com.tpe.student_management.repository.logic;

import com.tpe.student_management.entity.classes.logic.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LessonRepository extends JpaRepository<Lesson, Long> {
    boolean existsByNameIgnoreCase(String lessonName);

    Optional<Lesson> findByName(String name);
}
