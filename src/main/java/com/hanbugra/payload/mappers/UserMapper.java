package com.hanbugra.payload.mappers;

import com.hanbugra.entity.concretes.user.User;

import com.hanbugra.payload.request.abstracts.BaseUserRequest;
import com.hanbugra.payload.request.user.StudentRequest;
import com.hanbugra.payload.request.user.TeacherRequest;
import com.hanbugra.payload.request.user.UserRequest;
import com.hanbugra.payload.response.user.StudentResponse;
import com.hanbugra.payload.response.user.TeacherResponse;
import com.hanbugra.payload.response.user.UserResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;


@Component
@RequiredArgsConstructor
public class UserMapper {

    private final LessonProgramMapper lessonProgramMapper;

    public User mapUserRequestToUser(BaseUserRequest userRequest) {
        return User.builder()
                .username(userRequest.getUsername())
                .name(userRequest.getName())
                .surname(userRequest.getSurname())
                .password(userRequest.getPassword())
                .ssn(userRequest.getSsn())
                .birthDay(userRequest.getBirthDay())
                .birthPlace(userRequest.getBirthPlace())
                .phoneNumber(userRequest.getPhoneNumber())
                .gender(userRequest.getGender())
                .email(userRequest.getEmail())
                .build();
    }

    public UserResponse mapUserToUserResponse(User user) {
        return UserResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .name(user.getName())
                .surname(user.getSurname())
                .phoneNumber(user.getPhoneNumber())
                .gender(user.getGender())
                .birthDay(user.getBirthDay())
                .birthPlace(user.getBirthPlace())
                .ssn(user.getSsn())
                .email(user.getEmail())
                .userRole(user.getUserRole().getRoleType().name())
                .build();
    }

    public User mapTeacherRequestToUser(TeacherRequest teacherRequest) {
        return User.builder()
                .name(teacherRequest.getName())
                .surname(teacherRequest.getSurname())
                .ssn(teacherRequest.getSsn())
                .username(teacherRequest.getUsername())
                .birthDay(teacherRequest.getBirthDay())
                .birthPlace(teacherRequest.getBirthPlace())
                .password(teacherRequest.getPassword())
                .phoneNumber(teacherRequest.getPhoneNumber())
                .email(teacherRequest.getEmail())
                .isAdvisor(teacherRequest.getIsAdvisorTeacher())
                .gender(teacherRequest.getGender())
                .build();
    }

    public TeacherResponse mapUserToTeacherResponse(User teacher) {
        return TeacherResponse.builder()
                .userId(teacher.getId())
                .username(teacher.getUsername())
                .name(teacher.getName())
                .surname(teacher.getSurname())
                .birthDay(teacher.getBirthDay())
                .birthPlace(teacher.getBirthPlace())
                .ssn(teacher.getSsn())
                .phoneNumber(teacher.getPhoneNumber())
                .gender(teacher.getGender())
                .email(teacher.getEmail())
                .lessonPrograms(teacher.getLessonProgramList()
                        .stream()
                        .map(lessonProgramMapper::mapLessonProgramToLessonProgramResponse)
                        .collect(Collectors.toSet()))
                .isAdvisorTeacher(teacher.getIsAdvisor())
                .build();

    }

    public User mapStudentRequestToUser(StudentRequest studentRequest) {
        return User.builder()
                .motherName(studentRequest.getMotherName())
                .fatherName(studentRequest.getFatherName())
                .birthDay(studentRequest.getBirthDay())
                .birthPlace(studentRequest.getBirthPlace())
                .name(studentRequest.getName())
                .surname(studentRequest.getSurname())
                .password(studentRequest.getPassword())
                .username(studentRequest.getUsername())
                .ssn(studentRequest.getSsn())
                .email(studentRequest.getEmail())
                .phoneNumber(studentRequest.getPhoneNumber())
                .gender(studentRequest.getGender())
                .build();
    }

    public StudentResponse mapUserToStudentResponse(User student) {
        return StudentResponse.builder()
                .userId(student.getId())
                .username(student.getUsername())
                .name(student.getName())
                .surname(student.getSurname())
                .birthDay(student.getBirthDay())
                .birthPlace(student.getBirthPlace())
                .phoneNumber(student.getPhoneNumber())
                .gender(student.getGender())
                .email(student.getEmail())
                .fatherName(student.getFatherName())
                .motherName(student.getMotherName())
                .studentNumber(student.getStudentNumber())
                .isActive(student.getIsActive())
                .build();
    }

    public User mapUserRequestToUpdatedUser(UserRequest userRequest, Long userId) {
        return mapUserRequestToUser(userRequest)
                .toBuilder() //Olusan nesneyi tekrar duznelenebilir hale getirir
                .id(userId)
                .build();
    }

    public User mapTeacherRequestToUpdatedUser(TeacherRequest userRequest, Long userId) {
        return mapTeacherRequestToUser(userRequest)
                .toBuilder()
                .id(userId)
                .build();
    }

    public User mapStudentRequestToUpdatedUser(StudentRequest studentRequest, Long userId) {
        return mapStudentRequestToUser(studentRequest)
                .toBuilder()
                .id(userId)
                .build();
    }

}
