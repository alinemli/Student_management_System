package com.tpe.student_management.payload.mapper;

import com.tpe.student_management.entity.classes.logic.Lesson;
import com.tpe.student_management.payload.request.logic.LessonRequestDTO;
import com.tpe.student_management.payload.response.logic.LessonResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class LessonMapper {
    public Lesson mapLessonRequestDTOToLesson(LessonRequestDTO dto){
        return Lesson.builder()
                .name(dto.getName())
                .creditScore(dto.getCreditScore())
                .isMandatory(dto.getIsMandatory())
                .build();
    }

    public LessonResponseDTO mapLessonToLessonResponseDTO(Lesson lesson){
        return LessonResponseDTO.builder()
                .id(lesson.getId())
                .name(lesson.getName())
                .creditScore(lesson.getCreditScore())
                .isMandatory(lesson.getIsMandatory())
                .build();
    }

    public Lesson mapLessonRequestDTOToUpdatedLesson(Long lessonId, LessonRequestDTO lessonRequest) {
        return Lesson.builder()
                .id(lessonId)
                .name(lessonRequest.getName())
                .creditScore(lessonRequest.getCreditScore())
                .isMandatory(lessonRequest.getIsMandatory())
                .build();
    }
}
