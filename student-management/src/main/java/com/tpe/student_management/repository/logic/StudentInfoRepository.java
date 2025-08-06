package com.tpe.student_management.repository.logic;

import com.tpe.student_management.entity.classes.logic.StudentInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface StudentInfoRepository extends JpaRepository<StudentInfo, Long> {
    List<StudentInfo> findAllByStudentId(Long studentId);

    @Query("select s from StudentInfo s where s.teacher.username = ?1")
    Page<StudentInfo> findByTeacherUsername(String username, Pageable pageable);

    @Query("select s from StudentInfo s where s.student.username = ?1")
    Page<StudentInfo> findByStudentUsername(String username, Pageable pageable);
}
