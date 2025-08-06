package com.tpe.student_management.service.logic;

import com.tpe.student_management.entity.classes.logic.EducationTerm;
import com.tpe.student_management.entity.classes.logic.Lesson;
import com.tpe.student_management.entity.classes.logic.StudentInfo;
import com.tpe.student_management.entity.classes.user.User;
import com.tpe.student_management.entity.enums.Note;
import com.tpe.student_management.entity.enums.Role;
import com.tpe.student_management.exception.ConflictException;
import com.tpe.student_management.exception.ResourceNotFoundException;
import com.tpe.student_management.payload.mapper.StudentInfoMapper;
import com.tpe.student_management.payload.messages.ErrorMessages;
import com.tpe.student_management.payload.request.logic.StudentInfoRequestDTO;
import com.tpe.student_management.payload.request.logic.StudentInfoUpdateRequestDTO;
import com.tpe.student_management.payload.response.logic.StudentInfoResponseDTO;
import com.tpe.student_management.repository.logic.StudentInfoRepository;
import com.tpe.student_management.service.helpers.MethodHelper;
import com.tpe.student_management.service.helpers.PageableHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@Service
@RequiredArgsConstructor
public class StudentInfoService {
    private final StudentInfoRepository studentInfoRepository;
    private final MethodHelper methodHelper;
    private final LessonService lessonService;
    private final EducationTermService educationTermService;
    private final StudentInfoMapper studentInfoMapper;
    private final PageableHelper pageableHelper;

    @Value("${variable.midterm_impact_percentage}")
    private Double midtermImpact;

    @Value("${variable.final_impact_percentage}")
    private Double finalImpact;

    public StudentInfoResponseDTO save(StudentInfoRequestDTO dto, HttpServletRequest request) {
        String username = (String) request.getAttribute("username");

        //Kaydedilecek olan StudentInfo'ya vermem gereken bilgileri hazirliyorum.
        User student = methodHelper.isUserExist(dto.getStudentId());
        methodHelper.checkRole(student, Role.STUDENT);

        User teacher = methodHelper.isUserExistByUsername(username);
        Lesson lesson = lessonService.findById(dto.getLessonId());

        EducationTerm educationTerm = educationTermService.findEducationTermById(dto.getEducationTermId());

        //Eksik entityler tamam, sirada mantiksal islemler var.
        checkIfSameLessonExists(dto.getStudentId(), lesson.getName());

        //Ortalama puan hesaplamasi
        Double averageGrade = calculateAverageGrade(dto.getMidtermGrade(), dto.getFinalGrade());
        Note note = calculateLetterGrade(averageGrade);

        //Mapleme islemi
        StudentInfo studentInfo = studentInfoMapper.mapStudentInfoRequestDTOTOStudentInfo(dto, note, averageGrade);

        studentInfo.setStudent(student);
        studentInfo.setTeacher(teacher);
        studentInfo.setEducationTerm(educationTerm);
        studentInfo.setLesson(lesson);

        //save edilme kismi
        StudentInfo savedStudentInfo = studentInfoRepository.save(studentInfo);

        return studentInfoMapper.mapStudentInfoToStudentInfoResponseDTO(savedStudentInfo);
    }

    private void checkIfSameLessonExists(Long studentId, String lessonName){
        //findAllByStudentAndLesson
        boolean exists = studentInfoRepository.findAllByStudentId(studentId)
                .stream().anyMatch(s -> s.getLesson().getName().equalsIgnoreCase(lessonName));

        if (exists){
            throw new ConflictException(String.format(ErrorMessages.LESSON_NAME_ALREADY_EXISTS, lessonName));
        }
    }

    private Note calculateLetterGrade(Double averageGrade){
        //switch te kullanilabilir
        if (averageGrade < 50.0){
            return Note.FF;
        }else if (averageGrade < 60.0) {
            return Note.DD;
        }else if (averageGrade < 65.0) {
            return Note.DC;
        }else if (averageGrade < 70.0){
            return Note.CC;
        }else if (averageGrade < 75.0) {
            return Note.CB;
        }else if (averageGrade < 80.0) {
            return Note.BB;
        }else if (averageGrade < 85.0) {
            return Note.BA;
        }else if (averageGrade < 90.0) {
            return Note.BB;
        } else{
            return Note.AA;
        }
    }

    private Double calculateAverageGrade(Double midtermGrade, Double finalGrade){
        return ((midtermGrade * midtermImpact) + (finalGrade * finalImpact));
    }

    private StudentInfo findStudentInfoById(Long id){
        return studentInfoRepository.findById(id).orElseThrow(()->
                new ResourceNotFoundException(String.format(ErrorMessages.STUDENT_INFO_ID_NOT_FOUND, id)));
    }

    public void deleteById(Long id) {
        //silinecek olan studentinfo icerisindeki ogretmen ile, istegi atan ogretmen ayni mi kontrol edilmeliydi
        //practice
        studentInfoRepository.delete(findStudentInfoById(id));
    }

    public Page<StudentInfoResponseDTO> findAllStudentInfo(int page, int size, String sortBy, Sort.Direction order) {
        Pageable pageable = pageableHelper.getPageableWithProps(page, size, sortBy, order);

        return studentInfoRepository.findAll(pageable).map(studentInfoMapper::mapStudentInfoToStudentInfoResponseDTO);
    }

    public StudentInfoResponseDTO updateById(Long id, @Valid StudentInfoUpdateRequestDTO dto) {
        //halihazirda verilen id ile bir StudentInfo yoksa gerisine bakmaya gerek yok.
        StudentInfo existingStudentInfo = findStudentInfoById(id);

        //DTO'da verilen bilgilerin, POJO icin hazirlanmasi, getirilmesi
        Lesson lesson = lessonService.findById(dto.getLessonId());
        EducationTerm educationTerm = educationTermService.findEducationTermById(dto.getEducationTermId());

        //Yeni not ortalamasi hesabi.
        Double averageGrade = calculateAverageGrade(dto.getMidtermExam(), dto.getFinalExam());
        Note note = calculateLetterGrade(averageGrade);

        StudentInfo studentInfo = studentInfoMapper.mapStudentInfoUpdateRequestDTOToStudentInfo(dto, id, lesson,
                educationTerm, note, averageGrade);

        studentInfo.setStudent(existingStudentInfo.getStudent());
        studentInfo.setTeacher(existingStudentInfo.getTeacher());

        StudentInfo updatedStudentInfo = studentInfoRepository.save(studentInfo);

        return studentInfoMapper.mapStudentInfoToStudentInfoResponseDTO(updatedStudentInfo);
        //Bu da tercih edilebilirdi.
        //return studentInfoMapper.mapStudentInfoToStudentInfoResponseDTO(studentInfoRepository.save(studentInfo));
    }

    public Page<StudentInfoResponseDTO> findAllByTeacher(HttpServletRequest request, int page, int size, String sortBy,
                                                         Sort.Direction order) {
        Pageable pageable = pageableHelper.getPageableWithProps(page, size, sortBy, order);
        String username = (String) request.getAttribute("username");

        return studentInfoRepository.findByTeacherUsername(username, pageable)
                .map(studentInfoMapper::mapStudentInfoToStudentInfoResponseDTO);
    }

    public Page<StudentInfoResponseDTO> findAllByStudent(HttpServletRequest request, int page, int size, String sortBy, Sort.Direction order) {
        Pageable pageable = pageableHelper.getPageableWithProps(page, size, sortBy, order);
        String username = (String) request.getAttribute("username");

        return studentInfoRepository.findByStudentUsername(username, pageable)
                .map(studentInfoMapper::mapStudentInfoToStudentInfoResponseDTO);
    }
}
