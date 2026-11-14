package com.hanbugra.controller.user;

import com.hanbugra.messages.SuccessMessages;
import com.hanbugra.payload.request.LoginRequest;
import com.hanbugra.payload.request.UpdatePasswordRequest;
import com.hanbugra.payload.response.authentication.AuthResponse;
import com.hanbugra.service.user.AuthenticationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> authenticationUser(@RequestBody @Valid LoginRequest loginRequest) {
        return authenticationService.authenticateUser(loginRequest);
    }

    @PatchMapping("/updatePassword")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER', 'TEACHER', 'STUDENT')")
    public ResponseEntity<String> updatePassword( @Valid @RequestBody UpdatePasswordRequest updatePasswordRequest, HttpServletRequest request
    ) {

        authenticationService.updatePassword(updatePasswordRequest, request);
        String response = SuccessMessages.PASSWORD_CHANGED_SUCCESSFULLY_MESSAGE;

        return ResponseEntity.ok(response);

    }
}
