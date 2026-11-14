package com.hanbugra.service.user;

import com.hanbugra.entity.concretes.business.LessonProgram;
import com.hanbugra.entity.concretes.user.User;
import com.hanbugra.entity.enums.RoleType;
import com.hanbugra.messages.SuccessMessages;
import com.hanbugra.payload.mappers.UserMapper;
import com.hanbugra.payload.request.business.ChooseLessonProgramWithId;
import com.hanbugra.payload.request.user.StudentRequest;
import com.hanbugra.payload.request.user.StudentRequestWithoutPassword;
import com.hanbugra.payload.response.ResponseMessage;
import com.hanbugra.payload.response.user.StudentResponse;
import com.hanbugra.repository.user.UserRepository;
import com.hanbugra.security.service.SecurityContextUtils;
import com.hanbugra.service.business.LessonProgramService;
import com.hanbugra.service.helper.MethodHelper;
import com.hanbugra.service.validator.DateTimeValidator;
import com.hanbugra.service.validator.UniquePropertyValidator;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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


    public ResponseMessage<StudentResponse> saveStudent(StudentRequest studentRequest) {

        User advisorTeacher = methodHelper.getUserById(studentRequest.getAdvisorTeacherId());
        methodHelper.checkAdvisor(advisorTeacher);

        uniquePropertyValidator.checkDuplicate(
                studentRequest.getUsername(),
                studentRequest.getSsn(),
                studentRequest.getPhoneNumber(),
                studentRequest.getEmail()
        );

        User student = userMapper.mapStudentRequestToUser(studentRequest);

        student.setAdvisorTeacherId(advisorTeacher.getId());
        student.setPassword(passwordEncoder.encode(student.getPassword()));
        student.setUserRole(userRoleService.getUserRole(RoleType.STUDENT));
        student.setIsActive(true);
        student.setIsAdvisor(Boolean.FALSE);
        student.setStudentNumber(getLastNumber());

        return ResponseMessage.<StudentResponse>builder()
                .object(userMapper.mapUserToStudentResponse(userRepository.save(student)))
                .message(SuccessMessages.STUDENT_SAVED_SUCCESSFULLY_MESSAGE)
                .httpStatus(HttpStatus.CREATED)
                .build();

    }

    private int getLastNumber() {

        if (!userRepository.existsByUserRole_RoleType(RoleType.STUDENT)) {
            return 1000;
        }

        return userRepository.getMaxStudentNumber() + 1;
    }

    public ResponseMessage<?> changeStatusOfStudent(Long studentId, Boolean status) {

        User student = methodHelper.getUserById(studentId);
        methodHelper.checkRole(student, RoleType.STUDENT);
        student.setIsActive(status);
        userRepository.save(student);

        return ResponseMessage.builder()
                .message("Student is " + (status ? "active" : "passive"))
                .httpStatus(HttpStatus.OK)
                .build();
    }

    public ResponseEntity<String> updateStudent(StudentRequestWithoutPassword studentRequest, HttpServletRequest request) {

        String username = (String) request.getAttribute("username");
        User student = methodHelper.getUserByUsername(username);

        uniquePropertyValidator.checkUniqueProperties(student, studentRequest);

        student.setMotherName(studentRequest.getMotherName());
        student.setFatherName(studentRequest.getFatherName());
        student.setEmail(studentRequest.getEmail());
        student.setPhoneNumber(studentRequest.getPhoneNumber());

        userRepository.save(student);

        return ResponseEntity.ok(SuccessMessages.STUDENT_UPDATED_SUCCESSFULLY_MESSAGE);
    }

    public ResponseMessage<StudentResponse> updateStudentForManagers(Long userId, StudentRequest studentRequest) {

        User user = methodHelper.getUserById(userId);
        methodHelper.checkRole(user, RoleType.STUDENT);

        uniquePropertyValidator.checkUniqueProperties(user, studentRequest);

        if (studentRequest.getName() != null) {
            user.setName(studentRequest.getName());
        }

        if (studentRequest.getSurname() != null) {
            user.setSurname(studentRequest.getSurname());
        }

        if (studentRequest.getBirthDay() != null) {
            user.setBirthDay(studentRequest.getBirthDay());
        }

        if (studentRequest.getBirthPlace() != null) {
            user.setBirthPlace(studentRequest.getBirthPlace());
        }

        if (studentRequest.getSsn() != null) {
            user.setSsn(studentRequest.getSsn());
        }

        if (studentRequest.getEmail() != null) {
            user.setEmail(studentRequest.getEmail());
        }

        if (studentRequest.getPhoneNumber() != null) {
            user.setPhoneNumber(studentRequest.getPhoneNumber());
        }

        if (studentRequest.getGender() != null) {
            user.setGender(studentRequest.getGender());
        }

        if (studentRequest.getMotherName() != null) {
            user.setMotherName(studentRequest.getMotherName());
        }

        if (studentRequest.getFatherName() != null) {
            user.setFatherName(studentRequest.getFatherName());
        }

        if (studentRequest.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(studentRequest.getPassword()));
        }

        if (studentRequest.getAdvisorTeacherId() != null) {
            user.setAdvisorTeacherId(studentRequest.getAdvisorTeacherId());
        }

        return ResponseMessage.<StudentResponse>builder()
                .object(userMapper.mapUserToStudentResponse(userRepository.save(user)))
                .message(SuccessMessages.STUDENT_UPDATED_SUCCESSFULLY_MESSAGE)
                .httpStatus(HttpStatus.OK)
                .build();
    }

    public ResponseMessage<StudentResponse> addLessonProgramToStudent(String username, ChooseLessonProgramWithId chooseLessonProgramWithId) {

        User student = methodHelper.getUserByUsername(username);
        Set<LessonProgram> lessonProgramSet = lessonProgramService.getLessonProgramsByIdSet(chooseLessonProgramWithId.getLessonProgramId());
        Set<LessonProgram> studentCurrentLessonProgram = student.getLessonProgramList();
        dateTimeValidator.checkLessonPrograms(studentCurrentLessonProgram, lessonProgramSet);

        studentCurrentLessonProgram.addAll(lessonProgramSet);
        student.setLessonProgramList(studentCurrentLessonProgram);

        User savedStudent = userRepository.save(student);

        return ResponseMessage.<StudentResponse>builder()
                .message(SuccessMessages.LESSON_PROGRAM_ADDED_TO_STUDENT_SUCCESSFULLY_MESSAGE)
                .object(userMapper.mapUserToStudentResponse(savedStudent))
                .httpStatus(HttpStatus.OK)
                .build();
    }
}
