package com.tpe.student_management.controller.logic;

import com.tpe.student_management.payload.request.logic.MeetRequestDTO;
import com.tpe.student_management.payload.response.ResponseMessage;
import com.tpe.student_management.payload.response.logic.MeetResponseDTO;
import com.tpe.student_management.service.logic.MeetService;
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

@RestController
@RequestMapping("/meet")
@RequiredArgsConstructor
public class MeetController {
    private final MeetService meetService;

    @PostMapping("/save")
    @PreAuthorize("hasAnyAuthority('TEACHER')")
    public ResponseEntity<MeetResponseDTO> saveMeet(@RequestBody @Valid MeetRequestDTO dto, HttpServletRequest request){
        return new ResponseEntity<MeetResponseDTO>(meetService.saveMeet(dto, request), HttpStatus.CREATED);
    }

    //ODEVLER

    //******************************** findAllMeets ********************************
    @PreAuthorize("hasAnyAuthority( 'ADMIN')")
    @GetMapping("/getAll")  // http://localhost:8080/meet/getAll
    public List<MeetResponseDTO> findAllMeets(){
        return meetService.getAll();
    }
    //******************************** findMeetById ********************************
    @PreAuthorize("hasAnyAuthority( 'ADMIN')")
    @GetMapping("/getMeetById/{meetId}")  // http://localhost:8080/meet/getMeetById/1
    public ResponseMessage<MeetResponseDTO> findMeetById(@PathVariable Long meetId){
        return meetService.getMeetById(meetId);
    }
    //************************** findAllByAdvisorWithPage **************************
    @PreAuthorize("hasAnyAuthority('TEACHER')")
    @GetMapping("/getAllMeetByAdvisorAsPage")
    public ResponseEntity<Page<MeetResponseDTO>> getAllMeetByTeacher(HttpServletRequest httpServletRequest,
                                                                     @RequestParam(value = "page") int page,
                                                                     @RequestParam(value = "size") int size) {
        return meetService.getAllMeetByTeacher(httpServletRequest,page,size);
    }
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    public ResponseEntity deleteById(@PathVariable Long id, HttpServletRequest request){
        meetService.deleteById(id, request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/get-by-page")
    @PreAuthorize("hasAnyAuthority('ADMIN')")
    public ResponseEntity<Page<MeetResponseDTO>> getAllMeetsByPage(@RequestParam(defaultValue = "1") int page,
                                                                   @RequestParam(defaultValue = "25") int size,
                                                                   @RequestParam(defaultValue = "id") String sortBy,
                                                                   @RequestParam(defaultValue = "ASC") Sort.Direction order){
        return ResponseEntity.ok(meetService.findAllWithPage(page, size, sortBy, order));
    }

    @GetMapping("/get-by-student")
    @PreAuthorize("hasAnyAuthority('STUDENT')")
    public ResponseEntity<Page<MeetResponseDTO>> getAllMeetsByStudent(HttpServletRequest request,
                                                                      @RequestParam(defaultValue = "1") int page,
                                                                      @RequestParam(defaultValue = "25") int size,
                                                                      @RequestParam(defaultValue = "id") String sortBy,
                                                                      @RequestParam(defaultValue = "ASC") Sort.Direction order){
        return ResponseEntity.ok(meetService.findAllByStudent(request, page, size, sortBy, order));
    }

    @PutMapping("/update/{meetId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    public ResponseEntity<MeetResponseDTO> updateMeetById(@PathVariable Long id,
                                                          @RequestBody @Valid MeetRequestDTO dto,
                                                          HttpServletRequest request){
        return ResponseEntity.ok(meetService.updateMeetById(id, dto, request));
    }
}
