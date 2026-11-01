package com.hanbugra.payload.response.business;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.hanbugra.payload.response.user.StudentResponse;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MeetResponse {

    private Long id;

    private String description;

    private LocalDate date;

    private LocalTime startTime;
    private LocalTime stopTime;

    private List<StudentResponse> students;

    private String teacherName;
    @JsonIgnore
    private String ssn;
    private String username;
    private Long advisorTeacherId;

}

