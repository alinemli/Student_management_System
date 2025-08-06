package com.tpe.student_management.payload.mapper;

import com.tpe.student_management.entity.classes.logic.EducationTerm;
import com.tpe.student_management.entity.classes.logic.Lesson;
import com.tpe.student_management.entity.classes.logic.StudentInfo;
import com.tpe.student_management.entity.enums.Note;
import com.tpe.student_management.payload.request.logic.StudentInfoRequestDTO;
import com.tpe.student_management.payload.request.logic.StudentInfoUpdateRequestDTO;
import com.tpe.student_management.payload.response.logic.StudentInfoResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StudentInfoMapper {

    private final UserMapper userMapper;
    public StudentInfo mapStudentInfoRequestDTOTOStudentInfo(StudentInfoRequestDTO dto, Note note, Double average){
        return StudentInfo.builder()
                .infoNote(dto.getInfoNote())
                .absence(dto.getAbsence())
                .midtermGrade(dto.getMidtermGrade())
                .finalGrade(dto.getFinalGrade())
                .averageGrade(average)
                .letterNote(note)
                .build();
    }

    public StudentInfoResponseDTO mapStudentInfoToStudentInfoResponseDTO(StudentInfo studentInfo){
        return StudentInfoResponseDTO.builder()
                .lessonName(studentInfo.getLesson().getName())
                .creditScore(studentInfo.getLesson().getCreditScore())
                .isMandatory(studentInfo.getLesson().getIsMandatory())
                .educationTerm(studentInfo.getEducationTerm().getTerm())
                .id(studentInfo.getId())
                .absence(studentInfo.getAbsence())
                .midtermGrade(studentInfo.getMidtermGrade())
                .finalGrade(studentInfo.getFinalGrade())
                .infoNote(studentInfo.getInfoNote())
                .letterNote(studentInfo.getLetterNote())
                .average(studentInfo.getAverageGrade())
                .studentResponse(userMapper.mapUserToStudentResponseDTO(studentInfo.getStudent()))
                .build();
    }

    public StudentInfo mapStudentInfoUpdateRequestDTOToStudentInfo(StudentInfoUpdateRequestDTO dto,
                                                                   Long studentInfoRequestId, Lesson lesson,
                                                                   EducationTerm educationTerm, Note note,
                                                                   Double average){
        return StudentInfo.builder()
                .id(studentInfoRequestId)
                .infoNote(dto.getInfoNote())
                .midtermGrade(dto.getMidtermExam())
                .finalGrade(dto.getFinalExam())
                .absence(dto.getAbsentee())
                .lesson(lesson)
                .educationTerm(educationTerm)
                .letterNote(note)
                .averageGrade(average)
                .build();
    }
}
