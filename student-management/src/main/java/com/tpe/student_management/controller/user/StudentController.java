package com.tpe.student_management.controller.user;

import com.tpe.student_management.payload.request.logic.LessonProgramIdDTO;
import com.tpe.student_management.payload.request.user.StudentRequestDTO;
import com.tpe.student_management.payload.request.user.StudentRequestDTOWithoutPassword;
import com.tpe.student_management.payload.response.ResponseMessage;
import com.tpe.student_management.payload.response.user.StudentResponseDTO;
import com.tpe.student_management.service.user.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/student")
@RequiredArgsConstructor
public class StudentController {
    private final StudentService studentService;

    @PostMapping("/save")
    @PreAuthorize("hasAnyAuthority('ADMIN')")
    public ResponseEntity<ResponseMessage<StudentResponseDTO>> saveStudent(@RequestBody @Valid StudentRequestDTO dto){
        return new ResponseEntity<>(studentService.saveStudent(dto), HttpStatus.CREATED);
    }

    // ************************************************ updateStudentOwnInfo();
    // ---------- Ogrencilerin kendi bilgilerini guncelleyecegi method.
    // ---------- SIFRE guncellenemez!!!
    @PatchMapping("/update")   // http://localhost:8080/student/update
    @PreAuthorize("hasAnyAuthority('STUDENT')")
    public ResponseEntity<String> updateStudentOwnInfo(@RequestBody @Valid StudentRequestDTOWithoutPassword dto,
                                                HttpServletRequest request){
        return studentService.updateStudent(dto, request);
    }

    //************************************************* updateStudentById();
    //---------- Sadece yoneticilerin ogrencileri update edebilecegi method.
    @PutMapping("/update/{userId}")   // http://localhost:8080/student/update/2
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER')")
    public ResponseMessage<StudentResponseDTO>updateStudentById(
            @PathVariable Long userId,
            @RequestBody @Valid StudentRequestDTO studentRequest){
        return studentService.updateStudentById(userId,studentRequest);
    }

    // Not: addLessonProgramToStudentLessonsProgram() *************************
    // !!! Student kendine lessonProgram ekliyor
    @PreAuthorize("hasAnyAuthority('STUDENT')")
    @PostMapping("/addLessonProgramToStudent") // http://localhost:8080/student/addLessonProgramToStudent
    public ResponseMessage<StudentResponseDTO> addLessonProgram(HttpServletRequest request,
                                                             @RequestBody @Valid LessonProgramIdDTO lessonProgramIdDTO){
        String username = (String) request.getAttribute("username");
        return studentService.addLessonProgramToStudent(username, lessonProgramIdDTO);
    }

    @GetMapping("/change-status/{studentId}/{newStatus}")
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER')")
    public ResponseEntity<Map<String, Object>> changeStatusOfStudent(@PathVariable Long studentId,
                                                                     @PathVariable Boolean newStatus){
        return ResponseEntity.ok(studentService.changeStatusOfStudent(studentId, newStatus));
    }
}
