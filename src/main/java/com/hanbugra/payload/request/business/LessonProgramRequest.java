package com.hanbugra.payload.request.business;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hanbugra.entity.enums.Day;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalTime;
import java.util.Set;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class LessonProgramRequest {

    @NotNull(message = "Please enter day")
    private Day day;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm")
    @NotNull(message = "Please enter start time")
    private LocalTime startTime;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm")
    @NotNull(message = "Please enter stop time")
    private LocalTime stopTime;

    @NotNull(message = "Please select lesson")
    @Size(min = 1, message = "Lesson must not be empty")
    private Set<Long> lessonIdList;

    @NotNull(message = "Please enter education term")
    private Long educationTermId;

}
