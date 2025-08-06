package com.tpe.student_management.repository.logic;

import com.tpe.student_management.entity.classes.logic.LessonProgram;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

public interface LessonProgramRepository extends JpaRepository<LessonProgram, Long> {
    @Query("SELECT lp FROM LessonProgram lp WHERE SIZE(lp.users) = 0")
    //Set<User> oldugu icin query eklendi, garantiye alindi.
    List<LessonProgram> findByUsersIsNull();

    @Query("select l from LessonProgram l inner join l.users u where u.username = ?1")
    Set<LessonProgram> findLessonProgramByUsersUsername(String username);

    @Query("SELECT lp FROM LessonProgram lp WHERE SIZE(lp.users) > 0")
    List<LessonProgram> findByUsersIdIsNotNull();

    @Query("SELECT l FROM LessonProgram l WHERE l.id IN :lessonIdSet")
    Set<LessonProgram> findByIdList(Set<Long> lessonIdSet);
}
