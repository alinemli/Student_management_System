package com.tpe.student_management.service.user;

import com.tpe.student_management.entity.classes.logic.LessonProgram;
import com.tpe.student_management.entity.classes.user.User;
import com.tpe.student_management.entity.enums.Role;
import com.tpe.student_management.exception.ConflictException;
import com.tpe.student_management.payload.mapper.UserMapper;
import com.tpe.student_management.payload.messages.ErrorMessages;
import com.tpe.student_management.payload.messages.SuccessMessages;
import com.tpe.student_management.payload.request.user.TeacherRequestDTO;
import com.tpe.student_management.payload.response.ResponseMessage;
import com.tpe.student_management.payload.response.user.StudentResponseDTO;
import com.tpe.student_management.payload.response.user.TeacherResponseDTO;
import com.tpe.student_management.payload.response.user.UserResponseDTO;
import com.tpe.student_management.repository.user.UserRepository;
import com.tpe.student_management.service.helpers.MethodHelper;
import com.tpe.student_management.service.logic.LessonProgramService;
import com.tpe.student_management.service.validator.UniquePropertyValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.validation.Valid;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeacherService {
    private final UserRepository userRepository;
    private final UniquePropertyValidator uniquePropertyValidator;
    private final UserMapper userMapper;
    private final UserRoleService userRoleService;
    private final PasswordEncoder passwordEncoder;
    private final MethodHelper methodHelper;
    private final LessonProgramService lessonProgramService;

    public ResponseMessage<TeacherResponseDTO> saveTeacher(TeacherRequestDTO dto) {
        //Leson programlar getirildi
        Set<LessonProgram> lessonProgramSet =
                lessonProgramService.findAllLessonProgramsById(dto.getLessonIdList());
        //-----------------------------------
        uniquePropertyValidator.checkIfDuplicateProperty(
                dto.getUsername(),
                dto.getEmail(),
                dto.getSsn(),
                dto.getPhoneNumber()
        );

        User teacher = userMapper.mapTeacherRequestDTOToUser(dto);

        teacher.setUserRole(userRoleService.getUserRoleByRole(Role.TEACHER));

        //Lesson programlar setlendi
        teacher.setLessonProgramList(lessonProgramSet);

        teacher.setPassword(passwordEncoder.encode(teacher.getPassword()));

        User savedTeacher = userRepository.save(teacher);

        return ResponseMessage.<TeacherResponseDTO>builder()
                .message(SuccessMessages.TEACHER_CREATE_SUCCESS)
                .object(userMapper.mapUserToTeacherResponseDTO(savedTeacher))
                .build();
    }

    public List<StudentResponseDTO> getAllStudentsOfAdvisorByUsername(String username) {
        User teacher = methodHelper.isUserExistByUsername(username);

        methodHelper.checkAdvisor(teacher);

        return userRepository.findAllByAdvisorTeacherId(teacher.getId())
                .stream()
                .map(userMapper::mapUserToStudentResponseDTO)
                .collect(Collectors.toList());
    }

    // Not: updateTeacher() **********************************************************
    public ResponseMessage<TeacherResponseDTO> updateTeacherById(@Valid TeacherRequestDTO teacherRequest, Long userId) {
        User user = methodHelper.isUserExist(userId);
        // !!! Parametrede gelen id bir teacher a ait degilse exception firlatiliyor

        methodHelper.checkRole(user,Role.TEACHER);
        //Leson programlar getirildi
        Set<LessonProgram> lessonProgramSet =
                lessonProgramService.findAllLessonProgramsById(teacherRequest.getLessonIdList());
        //-----------------------------------
        // !!! unique kontrolu
        uniquePropertyValidator.checkUniqueProperties(user, teacherRequest);
        // !!! DTO --> POJO
        User updatedTeacher = userMapper.mapTeacherRequestToUpdatedUser(teacherRequest, userId);
        // !!! props. that doesn't exist in mappers

        updatedTeacher.setPassword(passwordEncoder.encode(teacherRequest.getPassword()));
        //Lesson programlar setlendi
        updatedTeacher.setLessonProgramList(lessonProgramSet);

        updatedTeacher.setUserRole(userRoleService.getUserRoleByRole(Role.TEACHER));

        User savedTeacher = userRepository.save(updatedTeacher);

        return ResponseMessage.<TeacherResponseDTO>builder()
                .object(userMapper.mapUserToTeacherResponseDTO(savedTeacher))
                .message(SuccessMessages.TEACHER_UPDATE_SUCCESS)
                .httpStatus(HttpStatus.OK)
                .build();
    }

    public ResponseMessage<UserResponseDTO> makeTeacherAdvisorById(Long teacherId) {
        // !!! Save de yazdigimiz ya varsa kontrolu
        User teacher = methodHelper.isUserExist(teacherId);
        // !!! id ile gelen uer Teacher mi kontrolu
        methodHelper.checkRole(teacher,Role.TEACHER);

        // !!! id ile gelen teacher zaten advisor mi kontrolu ?
        if(Boolean.TRUE.equals(teacher.getIsAdvisor())) { // condition : teacher.getIsAdvisor()
            throw new ConflictException(
                    String.format(ErrorMessages.TEACHER_ALREADY_ADVISOR, teacherId));
        }

        teacher.setIsAdvisor(Boolean.TRUE);
        userRepository.save(teacher);

        return ResponseMessage.<UserResponseDTO>builder()
                .message(SuccessMessages.TEACHER_NOW_ADVISOR)
                .object(userMapper.mapUserToUserResponseDTO(teacher))
                .httpStatus(HttpStatus.OK)
                .build();
    }

    public ResponseMessage<UserResponseDTO> makeAdvisorTeacherTeacherById(Long id) {
        User teacher = methodHelper.isUserExist(id);
        // !!! id ile gelen user Teacher mi kontrolu
        methodHelper.checkRole(teacher,Role.TEACHER);

        // !!! id ile gelen teacheradvisor mi kontrolu ?
        methodHelper.checkAdvisor(teacher);

        teacher.setIsAdvisor(Boolean.FALSE);
        userRepository.save(teacher);

        // !!! silinen advisor Teacherlarin Student lari varsa bu iliskinin de koparilmasi gerekiyor
        List<User> allStudents = userRepository.findAllByAdvisorTeacherId(id);
        if(!allStudents.isEmpty()) {
            allStudents.forEach(students -> students.setAdvisorTeacherId(null));
        }

        return ResponseMessage.<UserResponseDTO>builder()
                .message(SuccessMessages.ADVISOR_NOW_TEACHER)
                .object(userMapper.mapUserToUserResponseDTO(teacher))
                .httpStatus(HttpStatus.OK)
                .build();
    }

    public List<UserResponseDTO> getAllAdvisorTeachers(){
        return userRepository.findAllByIsAdvisor(Boolean.TRUE) // Derived query
                .stream()
                .map(userMapper::mapUserToUserResponseDTO)
                .collect(Collectors.toList());
    }
}
