package com.tpe.student_management.controller.logic;

import com.tpe.student_management.payload.request.logic.StudentInfoRequestDTO;
import com.tpe.student_management.payload.request.logic.StudentInfoUpdateRequestDTO;
import com.tpe.student_management.payload.response.logic.StudentInfoResponseDTO;
import com.tpe.student_management.service.logic.StudentInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@RequestMapping("/student-info")
@RequiredArgsConstructor
public class StudentInfoController {
    private final StudentInfoService studentInfoService;

    @PostMapping("/save") //http://127.0.0.1:8080/student-info/save
    @PreAuthorize("hasAnyAuthority('TEACHER')")
    public ResponseEntity<StudentInfoResponseDTO> saveStudentInfo(@RequestBody @Valid StudentInfoRequestDTO dto,
                                                                  HttpServletRequest request){
        return new ResponseEntity<StudentInfoResponseDTO>(studentInfoService.save(dto, request), HttpStatus.CREATED);
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','TEACHER')")
    public ResponseEntity deleteById(@PathVariable Long id){
        studentInfoService.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER')")
    public ResponseEntity<Page<StudentInfoResponseDTO>> getAllStudentInfo(@RequestParam(defaultValue = "1") int page,
                                                                          @RequestParam(defaultValue = "25") int size,
                                                                          @RequestParam(defaultValue = "id") String sortBy,
                                                                          @RequestParam(defaultValue = "DESC") Sort.Direction order){
        return ResponseEntity.ok(studentInfoService.findAllStudentInfo(page, size, sortBy, order));
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    public ResponseEntity<StudentInfoResponseDTO> updateStudentById(@RequestBody @Valid StudentInfoUpdateRequestDTO dto,
                                                                    @PathVariable Long id){
        return ResponseEntity.ok(studentInfoService.updateById(id, dto));
    }

    @GetMapping("/get-by-teacher")
    @PreAuthorize("hasAnyAuthority('TEACHER')")
    public ResponseEntity<Page<StudentInfoResponseDTO>> getAllByTeacher(HttpServletRequest request,
                                                                        /*@PathVariable(required = false) Long teacherId*/
                                                                        @RequestParam(defaultValue = "1") int page,
                                                                        @RequestParam(defaultValue = "25") int size,
                                                                        @RequestParam(defaultValue = "id") String sortBy,
                                                                        @RequestParam(defaultValue = "ASC") Sort.Direction order){
        return ResponseEntity.ok(studentInfoService.findAllByTeacher(request, page, size, sortBy, order));
    }

    @GetMapping("/get-by-user")
    @PreAuthorize("hasAnyAuthority('STUDENT')")
    public ResponseEntity<Page<StudentInfoResponseDTO>> getAllByStudent(HttpServletRequest request,
                                                                        @RequestParam(defaultValue = "1") int page,
                                                                        @RequestParam(defaultValue = "25") int size,
                                                                        @RequestParam(defaultValue = "id") String sortBy,
                                                                        @RequestParam(defaultValue = "ASC") Sort.Direction order){
        return ResponseEntity.ok(studentInfoService.findAllByStudent(request, page, size, sortBy, order));
    }
}
