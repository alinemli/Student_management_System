package com.tpe.student_management.payload.response.logic;

import com.tpe.student_management.entity.classes.user.User;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class MeetResponseDTO {
    private Long id;
    private String description;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private List<User> students; // List<Long> studentIds ;
    private String teacherName;
    private String teacherSsn;
    private String username;
    private Long advisorTeacherId;
}
