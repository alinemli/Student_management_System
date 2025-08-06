package com.tpe.student_management.payload.request.logic;

import lombok.*;

import javax.validation.constraints.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class StudentInfoRequestDTO {
    @NotNull(message = "please select education term")
    private Long educationTermId;

    @DecimalMax("100.0")
    @DecimalMin("0.0")
    @NotNull(message = "Please enter midterm exam")
    private Double midtermGrade;

    @DecimalMax("100.0")
    @DecimalMin("0.0")
    @NotNull(message = "Please enter final exam")
    private Double finalGrade;

    @NotNull(message = "Please enter absentee")
    private Integer absence;

    @NotNull(message = "Please enter info")
    @Size(min = 10, max=200, message = "Info should be at least 10 chars")
    @Pattern(regexp = "\\A(?!\\s*\\Z).+" ,message="Info must consist of the characters .")
    private String infoNote;

    @NotNull(message = "Please select lesson")
    private Long lessonId;

    @NotNull(message = "Please select student")
    private Long studentId;
}
