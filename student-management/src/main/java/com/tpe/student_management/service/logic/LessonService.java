package com.tpe.student_management.service.logic;

import com.tpe.student_management.entity.classes.logic.Lesson;
import com.tpe.student_management.exception.ConflictException;
import com.tpe.student_management.exception.ResourceNotFoundException;
import com.tpe.student_management.payload.mapper.LessonMapper;
import com.tpe.student_management.payload.messages.ErrorMessages;
import com.tpe.student_management.payload.messages.SuccessMessages;
import com.tpe.student_management.payload.request.logic.LessonRequestDTO;
import com.tpe.student_management.payload.response.ResponseMessage;
import com.tpe.student_management.payload.response.logic.LessonResponseDTO;
import com.tpe.student_management.repository.logic.LessonRepository;
import com.tpe.student_management.service.helpers.PageableHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LessonService {
    private final LessonRepository lessonRepository;
    private final LessonMapper lessonMapper;
    private final PageableHelper pageableHelper;

    public ResponseMessage<LessonResponseDTO> saveLesson(LessonRequestDTO lessonRequestDTO) {
        lessonExistsByLessonName(lessonRequestDTO.getName());
        return ResponseMessage.<LessonResponseDTO>builder()
                .object(lessonMapper.mapLessonToLessonResponseDTO(
                        lessonRepository.save(lessonMapper.mapLessonRequestDTOToLesson(lessonRequestDTO))))
                .message(SuccessMessages.LESSON_CREATE_SUCCESS)
                .httpStatus(HttpStatus.CREATED)
                .build();
    }

    private boolean lessonExistsByLessonName(String lessonName){ //Java - JAVA | JAVA - java
        boolean exists = lessonRepository.existsByNameIgnoreCase(lessonName);

        if (exists){
            throw new ConflictException(String.format(ErrorMessages.LESSON_NAME_ALREADY_EXISTS, lessonName));
        }else {
            return false;
        }
    }

    private Lesson findLessonById(Long id){
        return lessonRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException(String.format(ErrorMessages.LESSON_ID_NOT_FOUND, id)));
    }

    public Lesson findById(Long id){
        return findLessonById(id);
    }

    public void deleteLesson(Long lessonId) {
        lessonRepository.delete(findLessonById(lessonId));
    }

    public LessonResponseDTO findLessonByName(String name) {
        Lesson foundLesson = lessonRepository.findByName(name).orElseThrow(() ->
                new ResourceNotFoundException(String.format(ErrorMessages.LESSON_NAME_NOT_FOUND, name)));

        return lessonMapper.mapLessonToLessonResponseDTO(foundLesson);
    }

    public Page<LessonResponseDTO> findAllLessons(int page, int size, String sortBy, Sort.Direction order) {
        return lessonRepository.findAll(pageableHelper.getPageableWithProps(page, size, sortBy, order))
                .map(lessonMapper::mapLessonToLessonResponseDTO);
    }

    public Map<String, Object> findAllWithIds(Set<Long> idSet) {
        List<LessonResponseDTO> foundLessons = findAllLessonsByID(idSet).stream()
                .map(lessonMapper::mapLessonToLessonResponseDTO)
                .collect(Collectors.toList());

        Map<String, Object> map = new HashMap<>();
        map.put("message", "Found lessons with IDs: " + foundLessons.size() + " of " + idSet.size());
        map.put("foundLessons", foundLessons);

        return map;
    }

    public List<Lesson> findAllLessonsByID(Set<Long> idSet){
        return lessonRepository.findAllById(idSet);
    }

    //Ustteki metodun orijinal hali asagidaki gibidir.
    /*
    public Set<Lesson> getLessonByLessonIdSet(Set<Long> idSet) {
        return idSet.stream() // Stream<Long>
                .map(this::findLessonById)
                .collect(Collectors.toSet());
    }*/
    public LessonResponseDTO updateLessonById(Long lessonId, LessonRequestDTO lessonRequest) {

        Lesson lesson = findLessonById(lessonId);
        // !!! requeste ders ismi degisti ise unique olmasi gerekiyor kontrolu
        if(!(lesson.getName().equals(lessonRequest.getName())) &&
                        (lessonRepository.existsByNameIgnoreCase(lessonRequest.getName()))){
            throw new ConflictException(String.format(ErrorMessages.LESSON_NAME_ALREADY_EXISTS, lessonRequest.getName()));
        }
        // !!! DTO --> POJO
        Lesson updatedLesson = lessonMapper.mapLessonRequestDTOToUpdatedLesson(lessonId, lessonRequest);

        updatedLesson.setLessonPrograms(lesson.getLessonPrograms());

        Lesson savedLesson = lessonRepository.save(updatedLesson);

        return lessonMapper.mapLessonToLessonResponseDTO(savedLesson);
    }
}