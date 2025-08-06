package com.tpe.student_management.controller.logic;

import com.tpe.student_management.payload.request.logic.LessonRequestDTO;
import com.tpe.student_management.payload.response.ResponseMessage;
import com.tpe.student_management.payload.response.logic.LessonResponseDTO;
import com.tpe.student_management.service.logic.LessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/lesson")
@RequiredArgsConstructor
public class LessonController {
    private final LessonService lessonService;

    @PostMapping("/save")
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER')")
    public ResponseMessage<LessonResponseDTO> saveLesson(@RequestBody @Valid LessonRequestDTO lessonRequestDTO){
        return lessonService.saveLesson(lessonRequestDTO);
    }

    @DeleteMapping("/delete/{lessonId}")
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER')")
    public ResponseEntity deleteLesson(@PathVariable Long lessonId){
        lessonService.deleteLesson(lessonId);
        return ResponseEntity.noContent().build(); //204 No Content doner
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER')")
    public ResponseEntity<LessonResponseDTO> getLessonByLessonName(@RequestParam String name){
        return ResponseEntity.ok(lessonService.findLessonByName(name));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER')")
    public ResponseEntity<Page<LessonResponseDTO>> getAllPages(@RequestParam int page,
                                                               @RequestParam(defaultValue = "25") int size,
                                                               @RequestParam(defaultValue = "name") String sortBy,
                                                               @RequestParam(defaultValue = "ASC") Sort.Direction order){
        return ResponseEntity.ok(lessonService.findAllLessons(page, size, sortBy, order));
    }

    @GetMapping("/search-by")
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER')") //******* .../search-by?lessonId=1,2,3,4,5
    public ResponseEntity<Map<String, Object>> getLessonsWithIds(@RequestParam("lessonId") Set<Long> idSet){
        return ResponseEntity.ok(lessonService.findAllWithIds(idSet));
    }

    //************************************* updateLessonById ODEV
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER')")
    @PutMapping("/update/{lessonId}") // http://localhost:8080/lessons/update/1
    public ResponseEntity<LessonResponseDTO> updateLessonById(@PathVariable Long lessonId,
                                                              @RequestBody LessonRequestDTO lessonRequest){
        return ResponseEntity.ok(lessonService.updateLessonById(lessonId, lessonRequest));
    }

}
