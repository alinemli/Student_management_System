package com.tpe.student_management.payload.mapper;

import com.tpe.student_management.entity.classes.logic.Meet;
import com.tpe.student_management.payload.request.logic.MeetRequestDTO;
import com.tpe.student_management.payload.response.logic.MeetResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class MeetMapper {

    public Meet mapMeetRequestDTOToMeet(MeetRequestDTO meetRequest){
        return Meet.builder()
                .date(meetRequest.getDate())
                .startTime(meetRequest.getStartTime())
                .endTime(meetRequest.getStopTime())
                .description(meetRequest.getDescription())
                .build();
    }

    public Meet mapMeetRequestDTOToUpdatedMeet(MeetRequestDTO meetRequest, Long id){
        return Meet.builder()
                .id(id)
                .endTime(meetRequest.getStopTime())
                .startTime(meetRequest.getStartTime())
                .description(meetRequest.getDescription())
                .date(meetRequest.getDate())
                .build();
    }

    public MeetResponseDTO mapMeetToMeetResponseDTO(Meet meet){
        return MeetResponseDTO.builder()
                .id(meet.getId())
                .date(meet.getDate())
                .startTime(meet.getStartTime())
                .endTime(meet.getEndTime())
                .description(meet.getDescription())
                .advisorTeacherId(meet.getAdvisorTeacher().getId())
                .teacherSsn(meet.getAdvisorTeacher().getSsn())
                .teacherName(meet.getAdvisorTeacher().getFirstName())
                .students(meet.getStudentList())
                .build();
    }
}
