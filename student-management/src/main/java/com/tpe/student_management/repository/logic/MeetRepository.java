package com.tpe.student_management.repository.logic;

import com.tpe.student_management.entity.classes.logic.Meet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MeetRepository extends JpaRepository<Meet, Long>{
    List<Meet> findByAdvisorTeacherId(Long id);
    Page<Meet> findByAdvisorTeacherId(Long id, Pageable pageable);

    List<Meet> findByStudentListId(Long id);

    Page<Meet> findByStudentListId(Long id, Pageable pageable);
}
