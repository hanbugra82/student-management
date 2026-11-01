package com.hanbugra.payload.response.business;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LessonResponse {

    private Long lessonId;

    private String lessonName;

    private Integer creditScore;

    private Boolean isCompulsory;

}
