package com.hanbugra.payload.response.business;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.hanbugra.entity.concretes.business.EducationTerm;
import com.hanbugra.entity.enums.Day;
import com.hanbugra.payload.response.user.StudentResponse;
import com.hanbugra.payload.response.user.TeacherResponse;
import lombok.*;

import java.time.LocalTime;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LessonProgramResponse {

    private Long lessonProgramId;
    private Day day;
    private LocalTime startTime;
    private LocalTime stopTime;

    private Set<LessonResponse> lessonName;
    private EducationTermResponse educationTerm;

    private Set<TeacherResponse> teachers; //DTO mimarisinde cift yonlu iliski olmaz (bidirectional)
    //private Set<StudentResponse> students;

}

