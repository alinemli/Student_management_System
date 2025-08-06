package com.tpe.student_management.payload.response.logic;

import com.tpe.student_management.entity.enums.Note;
import com.tpe.student_management.entity.enums.Term;
import com.tpe.student_management.payload.response.user.StudentResponseDTO;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class StudentInfoResponseDTO {
    private Long id;
    private Double midtermGrade;
    private Double finalGrade;
    private Integer absence;
    private String infoNote;
    private String lessonName;
    private int creditScore;
    private boolean isMandatory;
    private Term educationTerm;
    private Double average;
    private Note letterNote;
    private StudentResponseDTO studentResponse;
}
