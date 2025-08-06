package com.tpe.student_management.payload.response.logic;


import com.tpe.student_management.entity.classes.logic.EducationTerm;
import com.tpe.student_management.entity.classes.logic.Lesson;
import com.tpe.student_management.entity.enums.Day;
import com.tpe.student_management.payload.response.user.StudentResponseDTO;
import com.tpe.student_management.payload.response.user.TeacherResponseDTO;
import lombok.*;

import java.time.LocalTime;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class LessonProgramResponseDTO {
    private Long id;
    private Day day;
    private LocalTime startTime;
    private LocalTime endTime;
    private Set<Lesson> lessons;
    private EducationTerm educationTerm;
    private Set<TeacherResponseDTO> teachers;
    private Set<StudentResponseDTO> students;
}
