package com.hanbugra.service.business;

import com.hanbugra.entity.concretes.business.Meet;
import com.hanbugra.entity.concretes.user.User;
import com.hanbugra.entity.enums.RoleType;
import com.hanbugra.exception.BadRequestException;
import com.hanbugra.exception.ConflictException;
import com.hanbugra.exception.ResourceNotFoundException;
import com.hanbugra.messages.ErrorMessages;
import com.hanbugra.messages.SuccessMessages;
import com.hanbugra.payload.mappers.MeetMapper;
import com.hanbugra.payload.request.business.MeetRequest;
import com.hanbugra.payload.response.ResponseMessage;
import com.hanbugra.payload.response.business.MeetResponse;
import com.hanbugra.repository.business.MeetRepository;
import com.hanbugra.service.helper.MethodHelper;
import com.hanbugra.service.helper.PageableHelper;
import com.hanbugra.security.service.SecurityContextUtils;
import com.hanbugra.service.user.UserService;
import com.hanbugra.service.validator.DateTimeValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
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


    public ResponseMessage<MeetResponse> saveMeet(MeetRequest meetRequest) {

        User advisorTeacher = methodHelper.getUserByUsername(
                SecurityContextUtils.getAuthenticatedUsername());
        methodHelper.checkAdvisor(advisorTeacher);
        dateTimeValidator.checkTimeWithException(meetRequest.getStartTime(), meetRequest.getStopTime());

        checkMeetConflict(
                advisorTeacher.getId(),
                meetRequest.getDate(),
                meetRequest.getStartTime(),
                meetRequest.getStopTime()
        );

        for (Long studentId : meetRequest.getStudentIds()) {

            User student = methodHelper.getUserById(studentId);

            methodHelper.checkRole(student, RoleType.STUDENT);

            checkMeetConflict(
                    studentId,
                    meetRequest.getDate(),
                    meetRequest.getStartTime(),
                    meetRequest.getStopTime()
            );
        }

        List<User> students = userService.getStudentById(meetRequest.getStudentIds());

        Meet meet = meetMapper.mapMeetRequestToMeet(meetRequest);
        meet.setStudentList(new HashSet<>(students));
        meet.setAdvisoryTeacher(advisorTeacher);
        Meet savedMeet = meetRepository.save(meet);

        return ResponseMessage.<MeetResponse>builder()
                .message(SuccessMessages.MEET_SAVED_SUCCESSFULLY_MESSAGE)
                .object(meetMapper.mapMeetToMeetResponse(savedMeet))
                .httpStatus(HttpStatus.CREATED)
                .build();
    }

    public ResponseMessage delete(Long meetId) {

        Meet meet = isMeetExistById(meetId);
        isTeacherControl(meet);
        meetRepository.deleteById(meetId);

        return ResponseMessage.builder()
                .message(SuccessMessages.MEET_DELETED_SUCCESSFULLY_MESSAGE)
                .httpStatus(HttpStatus.OK)
                .build();

    }

    public List<MeetResponse> getAllMeetByStudent() {

        User student = methodHelper.getUserByUsername(
                SecurityContextUtils.getAuthenticatedUsername());
        methodHelper.checkRole(student, RoleType.STUDENT);

        return meetRepository.findByStudentList_Id(student.getId())
                .stream()
                .map(meetMapper::mapMeetToMeetResponse)
                .collect(Collectors.toList());

    }

    public Page<MeetResponse> getAllMeetByTeacher(int page, int size) {

        User advisoryTeacher = methodHelper.getUserByUsername(
                SecurityContextUtils.getAuthenticatedUsername());
        methodHelper.checkAdvisor(advisoryTeacher);
        Pageable pageable = pageableHelper.getPageableWithProperties(page, size);

        return meetRepository.findByAdvisoryTeacher_Id(advisoryTeacher.getId(), pageable)
                .map(meetMapper::mapMeetToMeetResponse);

    }

    public ResponseMessage<MeetResponse> updateMeet(MeetRequest meetRequest, Long meetId) {

        Meet meet = isMeetExistById(meetId);
        isTeacherControl(meet);
        dateTimeValidator.checkTimeWithException(meetRequest.getStartTime(), meetRequest.getStopTime());

        if (!(meet.getDate().equals(meetRequest.getDate()) &&
                meet.getStartTime().equals(meetRequest.getStartTime()) &&
                meet.getStopTime().equals(meetRequest.getStopTime()))) {

            for (Long studentId : meetRequest.getStudentIds()) {
                checkMeetConflict(
                        studentId,
                        meetRequest.getDate(),
                        meetRequest.getStartTime(),
                        meetRequest.getStopTime()
                );
            }

            checkMeetConflict(
                    meet.getAdvisoryTeacher().getId(),
                    meetRequest.getDate(),
                    meetRequest.getStartTime(),
                    meetRequest.getStopTime()
            );

        }

        List<User> students = userService.getStudentById(meetRequest.getStudentIds());
        Meet updatedMeet = meetMapper.mapMeetUpdatedRequestToMeet(meetRequest, meetId);
        updatedMeet.setAdvisoryTeacher(meet.getAdvisoryTeacher());
        updatedMeet.setStudentList(new HashSet<>(students));
        Meet savedMeet = meetRepository.save(updatedMeet);

        return ResponseMessage.<MeetResponse>builder()
                .message(SuccessMessages.MEET_UPDATED_SUCCESSFULLY_MESSAGE)
                .httpStatus(HttpStatus.OK)
                .object(meetMapper.mapMeetToMeetResponse(savedMeet))
                .build();

    }

    private Meet isMeetExistById(Long meetId) {
        return meetRepository.findById(meetId).orElseThrow(
                () -> new ResourceNotFoundException(
                        String.format(ErrorMessages.MEET_NOT_FOUND_MESSAGE, meetId)
                )
        );
    }

    private void isTeacherControl(Meet meet) {
 
        User teacher = methodHelper.getUserByUsername(
                SecurityContextUtils.getAuthenticatedUsername());
        boolean isTeacher = teacher.getUserRole().getRoleType().equals(RoleType.TEACHER);
        boolean isOwner = meet.getAdvisoryTeacher().getId().equals(teacher.getId());

        if (isTeacher && !isOwner) {
            throw new BadRequestException(ErrorMessages.NOT_PERMITTED_METHOD_MESSAGE);
        }

    }

    private void checkMeetConflict(Long userId, LocalDate date, LocalTime startTime, LocalTime stopTime) {

        User user = userService.getUserByUserId(userId);

        List<Meet> meets;

        if (Boolean.TRUE.equals(user.getIsAdvisor())) {
            meets = meetRepository.findByAdvisoryTeacher_Id(userId);
        } else {
            meets = meetRepository.findByStudentList_Id(userId);
        }

        for (Meet meet : meets) {

            LocalTime existingStartTime = meet.getStartTime();
            LocalTime existingStopTime = meet.getStopTime();

            if (meet.getDate().equals(date)) {

                boolean isConflict =
                        (startTime.isAfter(existingStartTime) && startTime.isBefore(existingStopTime))
                        || (stopTime.isAfter(existingStartTime) && stopTime.isBefore(existingStopTime))
                        || (startTime.isBefore(existingStartTime) && stopTime.isAfter(existingStopTime))
                        || startTime.equals(existingStartTime)
                        || stopTime.equals(existingStopTime);

                if (isConflict) {
                    throw new ConflictException(ErrorMessages.MEET_HOURS_CONFLICT_MESSAGE);
                }
            }
        }
    }

    public Page<MeetResponse> getAllMeetByPage(int page, int size) {
        Pageable pageable = pageableHelper.getPageableWithProperties(page, size);

        return meetRepository.findAll(pageable)
                .map(meetMapper::mapMeetToMeetResponse);
    }

    public ResponseMessage<MeetResponse> getMeetById(Long meetId) {
        return ResponseMessage.<MeetResponse>builder()
                .message(SuccessMessages.MEET_FOUND_SUCCESSFULLY_MESSAGE)
                .httpStatus(HttpStatus.OK)
                .object(meetMapper.mapMeetToMeetResponse(isMeetExistById(meetId)))
                .build();
    }
}
