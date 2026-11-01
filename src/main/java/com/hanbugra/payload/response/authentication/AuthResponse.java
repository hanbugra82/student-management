package com.hanbugra.payload.response.authentication;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse {

    private String username;

    private String ssn;

    private String role;

    private String token;

    private String name;

}
