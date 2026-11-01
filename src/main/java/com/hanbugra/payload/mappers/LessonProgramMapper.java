package com.hanbugra.payload.mappers;

import com.hanbugra.entity.concretes.business.EducationTerm;
import com.hanbugra.entity.concretes.business.Lesson;
import com.hanbugra.entity.concretes.business.LessonProgram;

import com.hanbugra.payload.request.business.LessonProgramRequest;
import com.hanbugra.payload.response.business.LessonProgramResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class LessonProgramMapper {

    private final LessonMapper lessonMapper;

    public LessonProgram mapLessonProgramRequestToLessonProgram(LessonProgramRequest lessonProgramRequest, Set<Lesson> lessonSet, EducationTerm educationTerm) {

        return LessonProgram.builder()
                .startTime(lessonProgramRequest.getStartTime())
                .stopTime(lessonProgramRequest.getStopTime())
                .day(lessonProgramRequest.getDay())
                .lessons(lessonSet)
                .educationTerm(educationTerm)
                .build();

    }

    public LessonProgramResponse mapLessonProgramToLessonProgramResponse(LessonProgram lessonProgram) {

        return LessonProgramResponse.builder()
                .lessonProgramId(lessonProgram.getId())
                .day(lessonProgram.getDay())
                .startTime(lessonProgram.getStartTime())
                .stopTime(lessonProgram.getStopTime())
                .lessonName(lessonProgram.getLessons()
                        .stream()
                        .map(lessonMapper::mapLessonToLessonResponse)
                        .collect(Collectors.toSet()))
                .build();

    }

}

