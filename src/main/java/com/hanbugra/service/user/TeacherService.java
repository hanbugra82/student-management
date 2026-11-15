package com.hanbugra.service.user;

import com.hanbugra.entity.concretes.business.LessonProgram;
import com.hanbugra.entity.concretes.user.User;
import com.hanbugra.entity.enums.RoleType;
import com.hanbugra.exception.ConflictException;
import com.hanbugra.messages.ErrorMessages;
import com.hanbugra.messages.SuccessMessages;
import com.hanbugra.payload.mappers.UserMapper;
import com.hanbugra.payload.request.business.ChooseLessonProgramWithId;
import com.hanbugra.payload.request.user.TeacherRequest;
import com.hanbugra.payload.response.ResponseMessage;
import com.hanbugra.payload.response.user.StudentResponse;
import com.hanbugra.payload.response.user.TeacherResponse;
import com.hanbugra.payload.response.user.UserResponse;
import com.hanbugra.repository.user.UserRepository;
import com.hanbugra.service.business.LessonProgramService;
import com.hanbugra.service.helper.MethodHelper;
import com.hanbugra.security.service.SecurityContextUtils;
import com.hanbugra.service.validator.UniquePropertyValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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


    public ResponseMessage<TeacherResponse> saveTeacher(TeacherRequest teacherRequest) {

        Set<LessonProgram> lessonProgramSet =
                lessonProgramService.getLessonProgramsByIdSet(teacherRequest.getLessonsIdList());

        uniquePropertyValidator.checkDuplicate(
                teacherRequest.getUsername(),
                teacherRequest.getSsn(),
                teacherRequest.getPhoneNumber(),
                teacherRequest.getEmail()
        );

        User teacher = userMapper.mapTeacherRequestToUser(teacherRequest);

        teacher.setPassword(passwordEncoder.encode(teacher.getPassword()));
        teacher.setUserRole(userRoleService.getUserRole(RoleType.TEACHER));
        teacher.setIsAdvisor(teacherRequest.getIsAdvisorTeacher());
        teacher.setLessonProgramList(lessonProgramSet);

        User savedTeacher = userRepository.save(teacher);

        return ResponseMessage.<TeacherResponse>builder()
                .message(SuccessMessages.TEACHER_SAVED_SUCCESSFULLY_MESSAGE)
                .object(userMapper.mapUserToTeacherResponse(savedTeacher))
                .httpStatus(HttpStatus.CREATED)
                .build();
    }

    public List<StudentResponse> getAllStudentByAdvisorUsername() {
        User teacher = methodHelper.getUserByUsername(
                SecurityContextUtils.getAuthenticatedUsername());
        methodHelper.checkAdvisor(teacher);
        return userRepository.findByAdvisorTeacherId(teacher.getId())
                .stream()
                .map(userMapper::mapUserToStudentResponse)
                .collect(Collectors.toList());
    }

    public ResponseMessage<TeacherResponse> updateTeacherForManagers(TeacherRequest teacherRequest, Long userId) {

        User user = methodHelper.getUserById(userId);
        methodHelper.checkRole(user, RoleType.TEACHER);

        Set<LessonProgram> lessonPrograms =
                lessonProgramService.getLessonProgramsByIdSet(teacherRequest.getLessonsIdList());

        uniquePropertyValidator.checkUniqueProperties(user, teacherRequest);

        User updatedTeacher = userMapper.mapTeacherRequestToUpdatedUser(teacherRequest, userId);

        updatedTeacher.setPassword(passwordEncoder.encode(teacherRequest.getPassword()));
        updatedTeacher.setLessonProgramList(lessonPrograms);
        updatedTeacher.setUserRole(userRoleService.getUserRole(RoleType.TEACHER));
        updatedTeacher.setIsAdvisor(teacherRequest.getIsAdvisorTeacher());

        User savedTeacher = userRepository.save(updatedTeacher);

        return ResponseMessage.<TeacherResponse>builder()
                .object(userMapper.mapUserToTeacherResponse(savedTeacher))
                .message(SuccessMessages.TEACHER_UPDATED_SUCCESSFULLY_MESSAGE)
                .httpStatus(HttpStatus.OK)
                .build();
    }

    public ResponseMessage<UserResponse> saveAdvisorTeacher(Long teacherId) {

        User teacher = methodHelper.getUserById(teacherId);
        methodHelper.checkRole(teacher, RoleType.TEACHER);

        if (Boolean.TRUE.equals(teacher.getIsAdvisor())) {
            throw new ConflictException(
                    String.format(ErrorMessages.ADVISOR_TEACHER_ALREADY_EXISTS_MESSAGE, teacherId)
            );
        }

        teacher.setIsAdvisor(Boolean.TRUE);
        userRepository.save(teacher);

        return ResponseMessage.<UserResponse>builder()
                .message(SuccessMessages.ADVISOR_TEACHER_SAVED_SUCCESSFULLY_MESSAGE)
                .object(userMapper.mapUserToUserResponse(teacher))
                .httpStatus(HttpStatus.OK)
                .build();
    }

    public ResponseMessage<UserResponse> deleteAdvisorTeacherById(Long teacherId) {

        User teacher = methodHelper.getUserById(teacherId);
        methodHelper.checkRole(teacher, RoleType.TEACHER);
        methodHelper.checkAdvisor(teacher);

        teacher.setIsAdvisor(Boolean.FALSE);
        userRepository.save(teacher);

        List<User> allStudents = userRepository.findByAdvisorTeacherId(teacherId);

        if (!allStudents.isEmpty()) {
            allStudents.forEach(student -> student.setAdvisorTeacherId(null));

            userRepository.saveAll(allStudents);
        }

        return ResponseMessage.<UserResponse>builder()
                .message(SuccessMessages.ADVISOR_TEACHER_DELETED_SUCCESSFULLY_MESSAGE)
                .object(userMapper.mapUserToUserResponse(teacher))
                .httpStatus(HttpStatus.OK)
                .build();
    }

    public List<UserResponse> getAllAdvisorTeacher() {

        return userRepository.findByIsAdvisor(Boolean.TRUE)
                .stream()
                .map(userMapper::mapUserToUserResponse)
                .collect(Collectors.toList());
    }

    public ResponseMessage<TeacherResponse> addLessonProgramToTeacher(ChooseLessonProgramWithId chooseLessonProgramWithId) {

        User teacher = methodHelper.getUserById(chooseLessonProgramWithId.getTeacherId());
        methodHelper.checkRole(teacher, RoleType.TEACHER);
        Set<LessonProgram> lessonPrograms =
                lessonProgramService.getLessonProgramsByIdSet(chooseLessonProgramWithId.getLessonProgramId());

        teacher.getLessonProgramList().addAll(lessonPrograms);
        User savedTeacher = userRepository.save(teacher);

        return ResponseMessage.<TeacherResponse>builder()
                .message(SuccessMessages.TEACHER_UPDATED_SUCCESSFULLY_MESSAGE)
                .object(userMapper.mapUserToTeacherResponse(savedTeacher))
                .httpStatus(HttpStatus.OK)
                .build();
    }
}
