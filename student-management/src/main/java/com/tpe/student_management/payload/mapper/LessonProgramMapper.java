package com.tpe.student_management.payload.mapper;

import com.tpe.student_management.entity.classes.logic.EducationTerm;
import com.tpe.student_management.entity.classes.logic.Lesson;
import com.tpe.student_management.entity.classes.logic.LessonProgram;
import com.tpe.student_management.payload.request.logic.LessonProgramRequestDTO;
import com.tpe.student_management.payload.response.logic.LessonProgramResponseDTO;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class LessonProgramMapper {
    public LessonProgram mapLessonProgramRequestDTOToLessonProgram(LessonProgramRequestDTO dto, Set<Lesson> lessons,
                                                                   EducationTerm educationTerm){
        return LessonProgram.builder()
                .day(dto.getDay())
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .lessons(lessons)
                .educationTerm(educationTerm)
                .build();
    }

    public LessonProgramResponseDTO mapLessonProgramToLessonProgramResponseDTO(LessonProgram lessonProgram){
        return LessonProgramResponseDTO.builder()
                .day(lessonProgram.getDay())
                .startTime(lessonProgram.getStartTime())
                .endTime(lessonProgram.getEndTime())
                .id(lessonProgram.getId())
                .lessons(lessonProgram.getLessons())
                .build();
    }
}
