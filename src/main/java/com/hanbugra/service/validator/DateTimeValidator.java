package com.hanbugra.service.validator;

import com.hanbugra.entity.concretes.business.LessonProgram;
import com.hanbugra.exception.BadRequestException;
import com.hanbugra.messages.ErrorMessages;

import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.Set;


@Component
public class DateTimeValidator {

    public void checkTimeWithException(LocalTime start, LocalTime stop) {
        if (!start.isBefore(stop)) {  //start 10:00, stop: 09:00
            throw new BadRequestException(ErrorMessages.TIME_NOT_VALID_MESSAGE);
        }
    }

    private Boolean isOverlapping(LessonProgram lp1, LessonProgram lp2) {

        if (!lp1.getDay().equals(lp2.getDay())) { //lp1: pazartesi, lp2:sali
            return false;
        }

        return lp1.getStartTime().isBefore(lp2.getStopTime()) && lp1.getStopTime().isAfter(lp2.getStartTime());
    }

    private void checkOverlapsWithinRequest(Set<LessonProgram> programs) {

        LessonProgram[] array = programs.toArray(new LessonProgram[0]);

        for (int i = 0; i < array.length; i++) {
            for (int j = i + 1; j < array.length; j++) {
                if (isOverlapping(array[i], array[j])) {
                    throw new BadRequestException(ErrorMessages.LESSON_PROGRAM_ALREADY_EXISTS_MESSAGE);
                }
            }
        }
    }

    private void checkOverlapsWithExisting(Set<LessonProgram> existingPrograms, Set<LessonProgram> requestedPrograms) {
        boolean hasOverlap = requestedPrograms.stream()
                .anyMatch(request -> existingPrograms.stream()
                        .anyMatch(existing -> isOverlapping(existing, request)));

        if (hasOverlap) {
            throw new BadRequestException(ErrorMessages.LESSON_PROGRAM_ALREADY_EXISTS_MESSAGE);
        }
    }

    public void checkLessonPrograms(Set<LessonProgram> existingPrograms, Set<LessonProgram> requestedPrograms) {

        if (requestedPrograms == null || requestedPrograms.isEmpty()) {
            return;
        }

        if (requestedPrograms.size() > 1) {
            checkOverlapsWithinRequest(requestedPrograms);
        }

        if (existingPrograms != null && !existingPrograms.isEmpty()) {
            checkOverlapsWithExisting(existingPrograms, requestedPrograms);
        }
    }
}