package com.tpe.student_management.service.logic;

import com.tpe.student_management.entity.classes.logic.Meet;
import com.tpe.student_management.entity.classes.user.User;
import com.tpe.student_management.entity.enums.Role;
import com.tpe.student_management.exception.BadRequestException;
import com.tpe.student_management.exception.ConflictException;
import com.tpe.student_management.exception.ResourceNotFoundException;
import com.tpe.student_management.payload.mapper.MeetMapper;
import com.tpe.student_management.payload.messages.ErrorMessages;
import com.tpe.student_management.payload.messages.SuccessMessages;
import com.tpe.student_management.payload.request.logic.MeetRequestDTO;
import com.tpe.student_management.payload.response.ResponseMessage;
import com.tpe.student_management.payload.response.logic.MeetResponseDTO;
import com.tpe.student_management.repository.logic.MeetRepository;
import com.tpe.student_management.service.helpers.MethodHelper;
import com.tpe.student_management.service.helpers.PageableHelper;
import com.tpe.student_management.service.user.UserService;
import com.tpe.student_management.service.validator.DateTimeValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MeetService {

    private final MeetRepository meetRepository;
    private final UserService userService;
    private final MethodHelper methodHelper;
    private final DateTimeValidator dateTimeValidator;
    private final MeetMapper meetMapper;
    private final PageableHelper pageableHelper;

    public MeetResponseDTO saveMeet(MeetRequestDTO dto, HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        User teacher = userService.findUserByUsername(username);

        //teacher'i bulduk, ama advisor mi?
        methodHelper.checkAdvisor(teacher);

        //meet'in oldugu gunde cakisma var mi?
        dateTimeValidator.checkTimeConflicts(dto.getStartTime(), dto.getStopTime());

        //BEN TEACHER'in ADVISOR OLDUGUNU BILIYORUM
        checkMeetDateTimeConflicts(teacher.getId(), dto.getDate(), dto.getStartTime(), dto.getStopTime());

        for (Long studentId : dto.getStudentIds()){
            //Kritik dizayn hatasi mevcut. Gorelim diye tuttuk.
            User user = methodHelper.isUserExist(studentId);
            methodHelper.checkRole(user, Role.STUDENT);

            checkMeetDateTimeConflicts(studentId, dto.getDate(), dto.getStartTime(), dto.getStopTime());
        }

        List<User> students = userService.findStudentsByIds(dto.getStudentIds());

        Meet meet = meetMapper.mapMeetRequestDTOToMeet(dto);

        meet.setStudentList(students);
        meet.setAdvisorTeacher(teacher);

        return meetMapper.mapMeetToMeetResponseDTO(meetRepository.save(meet));
    }

    private void checkMeetDateTimeConflicts(Long id, LocalDate date, LocalTime startTime, LocalTime endTime){

        List<Meet> meets;

        if (Boolean.TRUE.equals(userService.getUserByUserId(id).getIsAdvisor())){
            meets = meetRepository.findByAdvisorTeacherId(id);
        }else {
            meets = meetRepository.findByStudentListId(id);
        }

        //cakisma kontrolu
        for (Meet meet : meets){
            LocalTime existingStartTime = meet.getStartTime();
            LocalTime existingEndTime = meet.getEndTime();

            if (meet.getDate().equals(date) && (
                    (startTime.isAfter(existingStartTime) && startTime.isBefore(existingEndTime)) ||
                    (endTime.isAfter(existingStartTime) && endTime.isBefore(existingEndTime)) ||
                    (endTime.isAfter(existingEndTime) && startTime.isBefore(existingStartTime)) ||
                    (startTime.equals(existingStartTime) || endTime.equals(existingEndTime))
                    )){
                throw new ConflictException(ErrorMessages.MEET_HOURS_CONFLICT);
            }
        }
    }

    public void deleteById(Long id, HttpServletRequest request) {
        Meet meet = findById(id);

        checkIfTeacherOwnsMeet(meet, (String) request.getAttribute("username"));

        meetRepository.delete(meet);
    }

    private Meet findById(Long id){
        return meetRepository.findById(id).orElseThrow(()->
                new ResourceNotFoundException(String.format(ErrorMessages.MEET_ID_NOT_FOUND, id)));
    }

    private void checkIfTeacherOwnsMeet(Meet meet, String username){
        User teacher = methodHelper.isUserExistByUsername(username);

        if (teacher.getUserRole().getRole().equals(Role.TEACHER) && !meet.getAdvisorTeacher().getId().equals(teacher.getId())){
            throw new BadRequestException(ErrorMessages.NOT_PERMITTED_ACTION);
        }
    }

    public Page<MeetResponseDTO> findAllWithPage(int page, int size, String sortBy, Sort.Direction order) {
        Pageable pageable = pageableHelper.getPageableWithProps(page, size, sortBy, order);

        return meetRepository.findAll(pageable).map(meetMapper::mapMeetToMeetResponseDTO);
    }

    public Page<MeetResponseDTO> findAllByStudent(HttpServletRequest request, int page, int size, String sortBy,
                                                  Sort.Direction order) {
        String username = (String) request.getAttribute("username");
        User student = methodHelper.isUserExistByUsername(username);

        Pageable pageable = pageableHelper.getPageableWithProps(page, size, sortBy, order);

        return meetRepository.findByStudentListId(student.getId(), pageable)
                .map(meetMapper::mapMeetToMeetResponseDTO);
    }

    public List<MeetResponseDTO> getAll() {
        return meetRepository.findAll()
                .stream()
                .map(meetMapper::mapMeetToMeetResponseDTO)
                .collect(Collectors.toList());
    }

    public ResponseMessage<MeetResponseDTO> getMeetById(Long meetId) {
        return ResponseMessage.<MeetResponseDTO>builder()
                .message(SuccessMessages.MEET_FOUND)
                .httpStatus(HttpStatus.OK)
                .object(meetMapper.mapMeetToMeetResponseDTO(findById(meetId)))
                .build();
    }

    public ResponseEntity<Page<MeetResponseDTO>> getAllMeetByTeacher(HttpServletRequest httpServletRequest, int page, int size) {
        String userName = (String) httpServletRequest.getAttribute("username");
        User advisoryTeacher = userService.findUserByUsername(userName);
        methodHelper.checkAdvisor(advisoryTeacher);

        Pageable pageable = pageableHelper.getPageableWithProps(page,size);
        return ResponseEntity.ok(meetRepository.findByAdvisorTeacherId(advisoryTeacher.getId(), pageable)
                .map(meetMapper::mapMeetToMeetResponseDTO));
    }

    public MeetResponseDTO updateMeetById(Long meetId, @Valid MeetRequestDTO dto, HttpServletRequest request) {
        Meet meet = findById(meetId);
        //Kullanici teacher degilse satir 169daki metod hicbir sey yapmayacak.
        checkIfTeacherOwnsMeet(meet, (String) request.getAttribute("username"));
        dateTimeValidator.checkTimeConflicts(dto.getStartTime(), dto.getStopTime());

        //Cakisma kontrolu, sadece gerekli olan fieldlarda degisiklik varsa yapilmali.
        if (!(meet.getDate().equals(dto.getDate())
                && meet.getStartTime().equals(dto.getStartTime())
                && meet.getEndTime().equals(dto.getStopTime()))){
            //eger degisiklik yapildiysa, conflict kontrolu
            //student icin conflict kontrolu
            //buradaki kontrolun if disinda yapilmasi gerekirdi. O durumda kosul, student sayisinda bir degisiklik olup
            //olmamasi olurdu.
            for (Long studentId : dto.getStudentIds()){
                checkMeetDateTimeConflicts(studentId, dto.getDate(), dto.getStartTime(), dto.getStopTime());
            }

            //advisor teacher icin conflict kontrolu
            checkMeetDateTimeConflicts(meet.getAdvisorTeacher().getId(), dto.getDate(), dto.getStartTime(), dto.getStopTime());
        }

        //Eger conflict kontrolu yapilmazsa (tarih saat degismediyse) ve sadece student eklendiyse
        //yeni eklenen student'larin o tarih ve saatte bir meet'i var mi kontrolu yapilmiyor!!!
        //DTO'da gelen IDler ile, bulunan student'lar uyusuyor mu kontrol edilmeli.
        //Bkz. satir 178
        Meet updatedMeet = meetMapper.mapMeetRequestDTOToUpdatedMeet(dto, meetId);

        //updatedMeet'e eksik bilgilerin eklenmesi
        List<User> students = userService.findStudentsByIds(dto.getStudentIds());
        updatedMeet.setStudentList(students);
        updatedMeet.setAdvisorTeacher(meet.getAdvisorTeacher());

        Meet savedMeet = meetRepository.save(updatedMeet);

        return meetMapper.mapMeetToMeetResponseDTO(savedMeet);
    }
}
