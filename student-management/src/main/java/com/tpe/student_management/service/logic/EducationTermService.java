package com.tpe.student_management.service.logic;

import com.tpe.student_management.entity.classes.logic.EducationTerm;
import com.tpe.student_management.exception.BadRequestException;
import com.tpe.student_management.exception.ResourceNotFoundException;
import com.tpe.student_management.payload.mapper.EducationTermMapper;
import com.tpe.student_management.payload.messages.ErrorMessages;
import com.tpe.student_management.payload.messages.SuccessMessages;
import com.tpe.student_management.payload.request.logic.EducationTermRequestDTO;
import com.tpe.student_management.payload.response.ResponseMessage;
import com.tpe.student_management.payload.response.logic.EducationTermResponseDTO;
import com.tpe.student_management.repository.logic.EducationTermRepository;
import com.tpe.student_management.service.helpers.PageableHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EducationTermService {
    private final EducationTermRepository educationTermRepository;
    private final EducationTermMapper educationTermMapper;
    private final PageableHelper pageableHelper;

    public EducationTermResponseDTO findById(Long id) {
        EducationTerm term = findEducationTerm(id);

        return educationTermMapper.mapEducationTermToEducationTermResponseDTO(term);
    }

    private EducationTerm findEducationTerm(Long id){
        return educationTermRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException(ErrorMessages.EDUCATION_TERM_NOT_FOUND));
    }

    public EducationTerm findEducationTermById(Long id){
        return findEducationTerm(id);
    }

    public List<EducationTermResponseDTO> getAllEducationTerms() {
        return educationTermRepository.findAll().stream()
                .map(educationTermMapper::mapEducationTermToEducationTermResponseDTO)
                .collect(Collectors.toList());
    }

    public Page<EducationTermResponseDTO> getAllEducationTermsByPage(int page, int size, String sortBy, Sort.Direction order) {
        return null;
    }

    public void deleteById(Long id) {
        findEducationTerm(id);

        educationTermRepository.deleteById(id);
    }

    public ResponseMessage<EducationTermResponseDTO> saveEducationTerm(@Valid EducationTermRequestDTO educationTermRequest) {
        validateEducationTermDates(educationTermRequest);
        EducationTerm savedEducationTerm =
                educationTermRepository.save(educationTermMapper.mapEducationTermRequestDTOToEducationTerm(educationTermRequest));
        return ResponseMessage.<EducationTermResponseDTO>builder()
                .message(SuccessMessages.EDUCATION_TERM_CREATE_SUCCESS)
                .object(educationTermMapper.mapEducationTermToEducationTermResponseDTO(savedEducationTerm))
                .httpStatus(HttpStatus.CREATED)
                .build();
    }

    private void validateEducationTermDatesForRequest(EducationTermRequestDTO educationTermRequest){
        // !!! bu metodda amacimiz requestten gelen registrationDate,StartDate ve endDate arasindaki
        // tarih sirasina gore dogru mu setlenmis onu kontrol etmek

        // registration > start
        if(educationTermRequest.getLastRegistrationDate().isAfter(educationTermRequest.getStartDate())){
            throw new ResourceNotFoundException(ErrorMessages.TERM_START_EARLIER_THAN_LAST_REGISTRATION);
        }
        // end > start
        if(educationTermRequest.getEndDate().isBefore(educationTermRequest.getStartDate())){
            throw new ResourceNotFoundException(ErrorMessages.TERM_END_EARLIER_THAN_START);
        }
    }

    // !!! yrd Metod - 3 ********************************************************************
    private void validateEducationTermDates(EducationTermRequestDTO educationTermRequest){


        validateEducationTermDatesForRequest(educationTermRequest); // Yrd Method - 2

        // !!! Bir yil icinde bir tane Guz donemi veya Yaz Donemi olmali kontrolu
        if(educationTermRepository.existsByTermAndYear( // JPQL
                educationTermRequest.getTerm(),educationTermRequest.getStartDate().getYear())){
            throw new ResourceNotFoundException(ErrorMessages.EDUCATION_TERM_ALREADY_EXISTS);
        }
        // !!! yil icine eklencek educationTerm, mevcuttakilerin tarihleri ile cakismamali ****************************
        if(educationTermRepository.findByYear(educationTermRequest.getStartDate().getYear())
                .stream()
                .anyMatch(educationTerm ->
                        (			educationTerm.getStartDate().equals(educationTermRequest.getStartDate()) //!!! 1. kontrol : baslama tarihleri ayni ise --> et1(10 kasim 2023) / YeniEt(10 kasim 2023)
                                || (educationTerm.getStartDate().isBefore(educationTermRequest.getStartDate())//!!! 2. kontrol : baslama tarihi mevcuttun baslama ve bitis tarihi ortasinda ise -->
                                && educationTerm.getEndDate().isAfter(educationTermRequest.getStartDate())) // Ornek : et1 ( baslama 10 kasim 20203 - bitme 20 kasim 20203)  - YeniEt ( baslama 15 kasim 2023 bitme 25 kasim 20203)
                                || (educationTerm.getStartDate().isBefore(educationTermRequest.getEndDate()) //!!! 3. kontrol bitis tarihi mevcuttun baslama ve bitis tarihi ortasinda ise
                                && educationTerm.getEndDate().isAfter(educationTermRequest.getEndDate()))// Ornek : et1 ( baslama 10 kasim 20203 - bitme 20 kasim 20203)  - YeniEt ( baslama 09 kasim 2023 bitme 15 kasim 20203)
                                || (educationTerm.getStartDate().isAfter(educationTermRequest.getStartDate()) //!!!4.kontrol : yeni eklenecek eskiyi tamamen kapsiyorsa
                                && educationTerm.getEndDate().isBefore(educationTermRequest.getEndDate()))//et1 ( baslama 10 kasim 20203 - bitme 20 kasim 20203)  - YeniEt ( baslama 09 kasim 2023 bitme 25 kasim 20203)
                        ))
        ) {
            throw new BadRequestException(ErrorMessages.TERM_CONFLICTS);
        }
    }

    public ResponseMessage<EducationTermResponseDTO> updateEducationTerm(
            Long id, @Valid EducationTermRequestDTO educationTermRequest) {
        // !!! ıd var mı ???
        findEducationTerm(id);
        // !!! gırılen tarıhler dogru mu ???
        validateEducationTermDates(educationTermRequest);

        EducationTerm educationTermUpdated =
                educationTermRepository.save(
                        educationTermMapper.mapEducationTermRequestDTOToUpdatedEducationTerm(id,educationTermRequest));

        return ResponseMessage.<EducationTermResponseDTO>builder()
                .message(SuccessMessages.EDUCATION_TERM_UPDATE_SUCCESS)
                .httpStatus(HttpStatus.OK)
                .object(educationTermMapper.mapEducationTermToEducationTermResponseDTO(educationTermUpdated))
                .build();
    }
}
