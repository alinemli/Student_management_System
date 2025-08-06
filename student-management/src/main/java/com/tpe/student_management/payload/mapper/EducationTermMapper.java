package com.tpe.student_management.payload.mapper;

import com.tpe.student_management.entity.classes.logic.EducationTerm;
import com.tpe.student_management.payload.request.logic.EducationTermRequestDTO;
import com.tpe.student_management.payload.response.logic.EducationTermResponseDTO;
import org.springframework.stereotype.Component;

import javax.validation.Valid;

@Component
public class EducationTermMapper {
    public EducationTermResponseDTO mapEducationTermToEducationTermResponseDTO(EducationTerm term){
        return EducationTermResponseDTO.builder()
                .id(term.getId())
                .term(term.getTerm())
                .startDate(term.getStartDate())
                .endDate(term.getEndDate())
                .lastRegistrationDate(term.getLastRegistrationDate())
                .build();
    }

    public EducationTerm mapEducationTermRequestDTOToEducationTerm(@Valid EducationTermRequestDTO educationTermRequest) {
        return EducationTerm.builder()
                .term(educationTermRequest.getTerm())
                .startDate(educationTermRequest.getStartDate())
                .endDate(educationTermRequest.getEndDate())
                .lastRegistrationDate(educationTermRequest.getLastRegistrationDate())
                .build();
    }

    public EducationTerm mapEducationTermRequestDTOToUpdatedEducationTerm(Long id,
                                                                          EducationTermRequestDTO educationTermRequest){
        return mapEducationTermRequestDTOToEducationTerm(educationTermRequest)
                .toBuilder()
                .id(id)
                .build();
    }

}
