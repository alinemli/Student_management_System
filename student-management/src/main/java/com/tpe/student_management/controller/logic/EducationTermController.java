package com.tpe.student_management.controller.logic;

import com.tpe.student_management.payload.request.logic.EducationTermRequestDTO;
import com.tpe.student_management.payload.response.ResponseMessage;
import com.tpe.student_management.payload.response.logic.EducationTermResponseDTO;
import com.tpe.student_management.service.logic.EducationTermService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.awt.print.Pageable;
import java.util.List;

@RestController
@RequestMapping("/education-term")
@RequiredArgsConstructor
public class EducationTermController {
    private final EducationTermService educationTermService;

    //************************************************** save() ODEV
    //nelere dikkat edilmeli? dusunerek yazin.
    @PostMapping("/save")// http://localhost:8080/educationTerms/save + JSON + POST
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER')")
    public ResponseMessage<EducationTermResponseDTO> saveEducationTerm(@RequestBody @Valid
                                                                      EducationTermRequestDTO educationTermRequest){
        return educationTermService.saveEducationTerm(educationTermRequest);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER','TEACHER')")
    public ResponseEntity<EducationTermResponseDTO> getEducationTermById(@PathVariable Long id){
        return ResponseEntity.ok(educationTermService.findById(id));
    }

    //************************************************** update() ODEV
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER')")
    @PutMapping("/update/{id}")// http://localhost:8080/educationTerms/update/1 + JSON
    public ResponseMessage<EducationTermResponseDTO>updateEducationTerm(@PathVariable Long id,
                                                                     @RequestBody @Valid EducationTermRequestDTO educationTermRequest ){
        return educationTermService.updateEducationTerm(id,educationTermRequest);
    }

    @GetMapping("/get-all")
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER','TEACHER')")
    public List<EducationTermResponseDTO> getAllEducationTerms(){
        return educationTermService.getAllEducationTerms();
    }

    // /get?page=1&size=25&sortBy=startDate&order=DESC
    // /get/page/1?sortBy=startDate&order=DESC GORULEBILIR

    @GetMapping("/get-all-page")
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER','TEACHER')")
    public Page<EducationTermResponseDTO> getAllEducationTermsWithPage(@RequestParam(defaultValue = "1") int page,
                                                                       @RequestParam(defaultValue = "25") int size,
                                                                       @RequestParam(defaultValue = "startDate") String sortBy,
                                                                       @RequestParam(defaultValue = "DESC") Sort.Direction order){
        return educationTermService.getAllEducationTermsByPage(page, size, sortBy, order);
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER')")
    public ResponseEntity<EducationTermResponseDTO> deleteEducationTermById(@PathVariable Long id){
        //En yaygin gorulen delete yapisi, no content response'tur
        educationTermService.deleteById(id);
        return ResponseEntity.noContent().build(); //204
    }
}
