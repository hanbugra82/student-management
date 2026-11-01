package com.hanbugra.payload.response.business;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.hanbugra.entity.enums.Term;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EducationTermResponse {

    private Long id;

    private Term term;

    private LocalDate startDate;
    private LocalDate endDate;

    private LocalDate lastRegistrationDate;

}
