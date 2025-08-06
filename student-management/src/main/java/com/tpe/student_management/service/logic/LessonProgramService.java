package com.tpe.student_management.service.logic;

import com.tpe.student_management.entity.classes.logic.EducationTerm;
import com.tpe.student_management.entity.classes.logic.Lesson;
import com.tpe.student_management.entity.classes.logic.LessonProgram;
import com.tpe.student_management.exception.BadRequestException;
import com.tpe.student_management.exception.ResourceNotFoundException;
import com.tpe.student_management.payload.mapper.LessonProgramMapper;
import com.tpe.student_management.payload.messages.ErrorMessages;
import com.tpe.student_management.payload.request.logic.LessonProgramRequestDTO;
import com.tpe.student_management.payload.response.logic.LessonProgramResponseDTO;
import com.tpe.student_management.repository.logic.LessonProgramRepository;
import com.tpe.student_management.service.helpers.PageableHelper;
import com.tpe.student_management.service.validator.DateTimeValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LessonProgramService {

    private final LessonProgramRepository lessonProgramRepository;
    private final LessonService lessonService;
    private final EducationTermService educationTermService;
    private final DateTimeValidator dateTimeValidator;
    private final LessonProgramMapper lessonProgramMapper;
    private final PageableHelper pageableHelper;

    public LessonProgramResponseDTO saveLessonProgram(LessonProgramRequestDTO dto) {
        //**** ID'lerin kontrolu basliyor
        List<Lesson> foundLessons = lessonService.findAllLessonsByID(dto.getLessonIdList());

        //DTO'dan gelen ID'ler ile DB'de eslsesen butun ID'leri getirdim.
        Set<Long> foundIds = foundLessons.stream().map(Lesson::getId).collect(Collectors.toSet());

        Set<Long> missingIds = new HashSet<>(dto.getLessonIdList());
        missingIds.removeAll(foundIds);

        //Practice: Hangi ID'ler eksik onu da mesaja ekleyin.
        if (!missingIds.isEmpty()){
            throw new ResourceNotFoundException(ErrorMessages.LESSON_ID_NOT_FOUND);
        }
        //****ID'lerin kontrolu bitiyor

        //Saat cakisma kontrolu
        dateTimeValidator.checkTimeConflicts(dto.getStartTime(), dto.getEndTime());
        //Saat cakisma bitti

        //EducationTerm var mi?
        EducationTerm term = educationTermService.findEducationTermById(dto.getEducationTermId());

        //List'i Set'e donusturdum.
        Set<Lesson> lessons = new HashSet<>(foundLessons);
        LessonProgram lessonProgram = lessonProgramMapper.mapLessonProgramRequestDTOToLessonProgram(dto, lessons, term);

        return lessonProgramMapper.mapLessonProgramToLessonProgramResponseDTO(lessonProgramRepository.save(lessonProgram));
    }

    public List<LessonProgramResponseDTO> findAllLessonPrograms() {
        return lessonProgramRepository.findAll().stream()
                .map(lessonProgramMapper::mapLessonProgramToLessonProgramResponseDTO)
                .collect(Collectors.toList());
    }

    public LessonProgramResponseDTO findLessonProgramById(Long id) {
        return lessonProgramMapper.mapLessonProgramToLessonProgramResponseDTO(findById(id));
    }

    private LessonProgram findById(Long id){
        return lessonProgramRepository.findById(id).orElseThrow(()->
                new ResourceNotFoundException(String.format(ErrorMessages.LESSON_PROGRAM_ID_NOT_FOUND, id)));
    }

    public List<LessonProgramResponseDTO> findAllUnassignedLessonPrograms() {
        return lessonProgramRepository.findByUsersIsNull().stream()
                .map(lessonProgramMapper::mapLessonProgramToLessonProgramResponseDTO)
                .collect(Collectors.toList());
    }

    public void deleteById(Long id) {
        lessonProgramRepository.delete(findById(id));
    }

    public Set<LessonProgramResponseDTO> findAllByUser(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");

        return lessonProgramRepository.findLessonProgramByUsersUsername(username).stream()
                .map(lessonProgramMapper::mapLessonProgramToLessonProgramResponseDTO)
                .collect(Collectors.toSet());
    }

    public List<LessonProgramResponseDTO> getAllAssigned() {
        return lessonProgramRepository.findByUsersIdIsNotNull()
                .stream()
                .map(lessonProgramMapper::mapLessonProgramToLessonProgramResponseDTO)
                .collect(Collectors.toList());
    }

    public Page<LessonProgramResponseDTO> getAllLessonProgramByPage(int page, int size, String sortBy,
                                                                    Sort.Direction order) {
        Pageable pageable = pageableHelper.getPageableWithProps(page,size,sortBy,order);
        return lessonProgramRepository.findAll(pageable)
                .map(lessonProgramMapper::mapLessonProgramToLessonProgramResponseDTO);
    }

    public Set<LessonProgram> findAllLessonProgramsById(Set<Long> lessonIdSet){

        Set<LessonProgram> lessonPrograms = lessonProgramRepository.findByIdList(lessonIdSet); // !!! JPQL

        if(lessonPrograms.isEmpty()){
            throw new BadRequestException(ErrorMessages.NO_LESSON_PROGRAM_FOUND);
        }
        return lessonPrograms;
    }

}
