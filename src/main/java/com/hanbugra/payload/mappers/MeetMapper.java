package com.hanbugra.payload.mappers;

import com.hanbugra.entity.concretes.business.Meet;
import com.hanbugra.payload.request.business.MeetRequest;
import com.hanbugra.payload.response.business.MeetResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;


@Component
@RequiredArgsConstructor
public class MeetMapper {

    private final UserMapper userMapper;

    public Meet mapMeetRequestToMeet(MeetRequest meetRequest) {
        return Meet.builder()
                .date(meetRequest.getDate())
                .startTime(meetRequest.getStartTime())
                .stopTime(meetRequest.getStopTime())
                .description(meetRequest.getDescription())
                .build();
    }

    public Meet mapMeetUpdatedRequestToMeet(MeetRequest meetRequest, Long meetId) {
        return mapMeetRequestToMeet(meetRequest)
                .toBuilder()
                .id(meetId)
                .build();
    }

    public MeetResponse mapMeetToMeetResponse(Meet meet) {
        return MeetResponse.builder()
                .id(meet.getId())
                .date(meet.getDate())
                .startTime(meet.getStartTime())
                .stopTime(meet.getStopTime())
                .description(meet.getDescription())

                .advisorTeacherId(meet.getAdvisoryTeacher().getId())
                .teacherName(meet.getAdvisoryTeacher().getName())
                .students(meet.getStudentList()
                        .stream()
                        .map(userMapper::mapUserToStudentResponse)
                        .collect(Collectors.toList()))
                .build();
    }

}
