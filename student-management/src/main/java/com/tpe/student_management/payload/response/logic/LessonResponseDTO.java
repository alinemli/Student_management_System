package com.tpe.student_management.payload.response.logic;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class LessonResponseDTO {
    private Long id;

    private String name;

    private Integer creditScore;

    private Boolean isMandatory;
}
