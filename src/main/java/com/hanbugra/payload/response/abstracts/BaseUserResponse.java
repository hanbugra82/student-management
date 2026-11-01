package com.hanbugra.payload.response.abstracts;

import com.hanbugra.entity.enums.Gender;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public abstract class BaseUserResponse {

    private Long userId;

    private String username;

    private String name;

    private String surname;

    private LocalDate birthDay;

    private String ssn;

    private String birthPlace;

    private String phoneNumber;

    private Gender gender;

    private String email;

    private String userRole;

}
