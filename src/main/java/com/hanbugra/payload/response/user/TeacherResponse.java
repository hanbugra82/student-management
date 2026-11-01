package com.hanbugra.payload.response.user;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.hanbugra.entity.concretes.business.LessonProgram;
import com.hanbugra.payload.response.abstracts.BaseUserResponse;
import com.hanbugra.payload.response.business.LessonProgramResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TeacherResponse extends BaseUserResponse {

    private Set<LessonProgramResponse> lessonPrograms;

    private Boolean isAdvisorTeacher;

}

