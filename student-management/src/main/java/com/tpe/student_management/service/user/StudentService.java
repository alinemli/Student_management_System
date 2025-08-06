package com.tpe.student_management.service.user;

import com.tpe.student_management.entity.classes.logic.LessonProgram;
import com.tpe.student_management.entity.classes.user.User;
import com.tpe.student_management.entity.classes.user.UserRole;
import com.tpe.student_management.entity.enums.Role;
import com.tpe.student_management.payload.mapper.UserMapper;
import com.tpe.student_management.payload.messages.SuccessMessages;
import com.tpe.student_management.payload.request.logic.LessonProgramIdDTO;
import com.tpe.student_management.payload.request.user.StudentRequestDTO;
import com.tpe.student_management.payload.request.user.StudentRequestDTOWithoutPassword;
import com.tpe.student_management.payload.response.ResponseMessage;
import com.tpe.student_management.payload.response.user.StudentResponseDTO;
import com.tpe.student_management.repository.user.UserRepository;
import com.tpe.student_management.service.helpers.MethodHelper;
import com.tpe.student_management.service.logic.LessonProgramService;
import com.tpe.student_management.service.validator.DateTimeValidator;
import com.tpe.student_management.service.validator.UniquePropertyValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class StudentService {
    private final UserRepository userRepository;
    private final MethodHelper methodHelper;
    private final UniquePropertyValidator uniquePropertyValidator;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserRoleService userRoleService;
    private final LessonProgramService lessonProgramService;
    private final DateTimeValidator dateTimeValidator;

    public ResponseMessage<StudentResponseDTO> saveStudent(StudentRequestDTO dto) {
        //advisor olarak verilen id ile bir kullanici var mi?
        User user = methodHelper.isUserExist(dto.getAdvisorTeacherId());
        //o kullanici bir advisor teacher mi?
        methodHelper.checkAdvisor(user);
        //buraya gelebilirsem user kesinlikle bir advisor teacher'dir.
        //unique kontroller
        uniquePropertyValidator.checkIfDuplicateProperty(
                dto.getUsername(),
                dto.getEmail(),
                dto.getSsn(),
                dto.getPhoneNumber()
        );
        User student = userMapper.mapStudentRequestDTOToUser(dto);
        student.setAdvisorTeacherId(user.getId());

        //sifre encode
        student.setPassword(passwordEncoder.encode(student.getPassword()));
        //rol setleme
        student.setUserRole(userRoleService.getUserRoleByRole(Role.STUDENT));
        //DIZAYN HATASI, YAZILMAMALI
        student.setIsAdvisor(Boolean.FALSE);
        //Bir student'in isAdvisor fieldinin null olmasi beklenir. Semantic olarak FALSE dendiginde, TRUE olma ihtimali
        //oldugu da belirtilir. null oldugunda ise, isAdvisor fieldinin student rolu ile hicbir alakasi olmadigi
        //belirtilir.

        student.setStudentNumber(getNewStudentNumber());

        return ResponseMessage.<StudentResponseDTO>builder()
                .message(SuccessMessages.STUDENT_CREATE_SUCCESS)
                .object(userMapper.mapUserToStudentResponseDTO(userRepository.save(student)))
                .build();
    }

    private Integer getNewStudentNumber(){
        if (!userRepository.existsByRole(Role.STUDENT)){ //jpql
            return 1000;
        }

        return userRepository.findMaxStudentNumber() + 1;
    }

    public Map<String, Object> changeStatusOfStudent(Long studentId, Boolean newStatus) {
        User user = methodHelper.isUserExist(studentId);
        methodHelper.checkRole(user, Role.STUDENT);
        /*
        if (newStatus.equals(user.isActive())){ //Boyle bir kontrol yapilabilirdi.

        }*/
        user.setActive(newStatus);
        userRepository.save(user);

        Map<String,Object> map = new HashMap<>();
        map.put("message", "New status set successfully!");
        map.put("newStatus", newStatus ? "active" : "false");

        return map;
    }

    public ResponseEntity<String> updateStudent(@Valid StudentRequestDTOWithoutPassword studentRequest,
                                                HttpServletRequest request) {
        String userName = (String) request.getAttribute("username");
        User student = userRepository.findByUsername(userName);

        // !!! unique kontrolu
        uniquePropertyValidator.checkUniqueProperties(student, studentRequest);

        student.setMotherName(studentRequest.getMotherName());
        student.setFatherName(studentRequest.getFatherName());
        student.setDateOfBirth(studentRequest.getDateOfBirth());
        student.setEmail(studentRequest.getEmail());
        student.setPhoneNumber(studentRequest.getPhoneNumber());
        student.setBirthPlace(studentRequest.getBirthPlace());
        student.setGender(studentRequest.getGender());
        student.setFirstName(studentRequest.getFirstName());
        student.setLastName(studentRequest.getLastName());
        student.setSsn(studentRequest.getSsn());

        userRepository.save(student);

        String message = SuccessMessages.USER_UPDATE;

        return ResponseEntity.ok(message);
    }

    public ResponseMessage<StudentResponseDTO> updateStudentById(Long userId,
                                                                 @Valid StudentRequestDTO studentRequest) {
        return null;
    }

    public ResponseMessage<StudentResponseDTO> addLessonProgramToStudent(String username,
                                                                         LessonProgramIdDTO lessonProgramIdDTO) {
        // !!! username kontrolu
        User student = methodHelper.isUserExistByUsername(username);
        // !!! talep edilen lessonProgramlar getiriliyor
        Set<LessonProgram> lessonProgramSet =
                lessonProgramService.findAllLessonProgramsById(lessonProgramIdDTO.getLessonProgramId());
        // !!! mevcuttaki lessonProgramlar getiriliyor
        Set<LessonProgram> studentCurrentLessonProgram = student.getLessonProgramList();
        // !!! talep edilen ile mevcutta bir cakisma var mi kontrolu
        dateTimeValidator.checkLessonPrograms(studentCurrentLessonProgram, lessonProgramSet);

        studentCurrentLessonProgram.addAll(lessonProgramSet);
        //we are updating the lesson program of the student
        student.setLessonProgramList(studentCurrentLessonProgram);

        User savedStudent = userRepository.save(student);

        return ResponseMessage.<StudentResponseDTO>builder()
                .message(SuccessMessages.LESSON_PROGRAM_ADDED_TO_STUDENT)
                .object(userMapper.mapUserToStudentResponseDTO(savedStudent))
                .httpStatus(HttpStatus.OK)
                .build();
    }
}
