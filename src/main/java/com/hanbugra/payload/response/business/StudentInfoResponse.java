package com.hanbugra.payload.response.business;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.hanbugra.entity.enums.Note;
import com.hanbugra.entity.enums.Term;
import com.hanbugra.payload.response.user.StudentResponse;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StudentInfoResponse {

    private Long id;

    private Double midtermExam;
    private Double finalExam;

    private Integer absentee;

    private String infoNote;

    private String lessonName;

    private Integer creditScore;

    private Boolean isCompulsory;

    private Term educationTerm;

    private Double average;

    private Note note;

    private StudentResponse studentResponse;

}

