package com.tpe.student_management.controller.logic;

import com.tpe.student_management.payload.request.logic.LessonProgramRequestDTO;
import com.tpe.student_management.payload.response.logic.LessonProgramResponseDTO;
import com.tpe.student_management.service.logic.LessonProgramService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/lesson-program")
@RequiredArgsConstructor
public class LessonProgramController {
    private final LessonProgramService lessonProgramService;

    @PostMapping("/save")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<LessonProgramResponseDTO> saveLessonProgram(@RequestBody @Valid LessonProgramRequestDTO dto){
        return new ResponseEntity<LessonProgramResponseDTO>(lessonProgramService.saveLessonProgram(dto), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<List<LessonProgramResponseDTO>> getAllLessonPrograms(){
        return ResponseEntity.ok(lessonProgramService.findAllLessonPrograms());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<LessonProgramResponseDTO> getLessonProgramById(@PathVariable Long id){
        return ResponseEntity.ok(lessonProgramService.findLessonProgramById(id));
    }

    @GetMapping("/unassigned")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER', 'TEACHER','STUDENT')")
    public ResponseEntity<List<LessonProgramResponseDTO>> getAllUnassignedLessonPrograms(){
        return ResponseEntity.ok(lessonProgramService.findAllUnassignedLessonPrograms());
    }

    //********************* getAllAssignedLessonPrograms() ODEV
    @GetMapping("/assigned") //http://localhost:8080/lessonPrograms/getAllAssigned
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER','TEACHER','STUDENT')")
    public List<LessonProgramResponseDTO> getAllAssigned(){
        return lessonProgramService.getAllAssigned();
    }

    //********************* getAllLessonProgramsWithPage() ODEV
    @GetMapping("/getAllLessonProgramByPage") // http://localhost:8080/lessonPrograms/getAllLessonProgramByPage?page=0&size=1&sort=id&type=desc
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER','TEACHER','STUDENT')")
    public Page<LessonProgramResponseDTO> getAllLessonProgramByPage (
            @RequestParam(value = "page") int page,
            @RequestParam(value = "size") int size,
            @RequestParam(value = "sort") String sort,
            @RequestParam(value = "type") Sort.Direction order){
        return lessonProgramService.getAllLessonProgramByPage(page,size,sort,order);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity deleteById(@PathVariable Long id){
        lessonProgramService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /*
    @GetMapping("/by-teacher")
    @PreAuthorize("hasAnyAuthority('TEACHER')")
    public ResponseEntity<Set<LessonProgramResponseDTO>> getAllByTeacher(HttpServletRequest request){
        return ResponseEntity.ok(lessonProgramService.findAllByUser(request));
    }

    @GetMapping("/by-student")
    @PreAuthorize("hasAnyAuthority('STUDENT')")
    public ResponseEntity<Set<LessonProgramResponseDTO>> getAllByStudent(HttpServletRequest request){
        return ResponseEntity.ok(lessonProgramService.findAllByUser(request));
    }
    */

    //2 metod yerine tek metodla bu is hallolur.

    @GetMapping("/by-teacher-student")
    @PreAuthorize("hasAnyAuthority('STUDENT', 'TEACHER')")
    public ResponseEntity<Set<LessonProgramResponseDTO>> getAllByUser(HttpServletRequest request){
        return ResponseEntity.ok(lessonProgramService.findAllByUser(request));
    }
}
