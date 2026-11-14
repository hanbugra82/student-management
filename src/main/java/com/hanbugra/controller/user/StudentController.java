package com.hanbugra.controller.user;

import com.hanbugra.payload.request.business.ChooseLessonProgramWithId;
import com.hanbugra.payload.request.user.StudentRequest;
import com.hanbugra.payload.request.user.StudentRequestWithoutPassword;
import com.hanbugra.payload.response.ResponseMessage;
import com.hanbugra.payload.response.user.StudentResponse;
import com.hanbugra.service.user.StudentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<ResponseMessage<StudentResponse>> saveStudent(@RequestBody @Valid StudentRequest studentRequest) {
        return ResponseEntity.ok(studentService.saveStudent(studentRequest));
    }

    @PatchMapping("/me")
    @PreAuthorize("hasAnyAuthority('STUDENT')")
    public ResponseEntity<String> updateStudent(@RequestBody @Valid StudentRequestWithoutPassword studentRequestWithoutPassword, HttpServletRequest request) {

        return studentService.updateStudent(studentRequestWithoutPassword, request);

    }

    @PutMapping("/{userId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<ResponseMessage<StudentResponse>> updateStudentForManagers(
            @PathVariable Long userId,
            @RequestBody @Valid StudentRequest studentRequest) {

        return ResponseEntity.ok(studentService.updateStudentForManagers(userId, studentRequest));

    }

    @PostMapping("/choose-lesson")
    @PreAuthorize("hasAnyAuthority('STUDENT')")
    public ResponseEntity<ResponseMessage<StudentResponse>> addLessonProgram(
            HttpServletRequest request,
            @RequestBody @Valid ChooseLessonProgramWithId chooseLessonProgramWithId) {

        String username = (String) request.getAttribute("username");
        return ResponseEntity.ok(studentService.addLessonProgramToStudent(username, chooseLessonProgramWithId));

    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<ResponseMessage<?>> changeStatusOfStudent(
            @PathVariable Long id,
            @RequestParam boolean status) {
        return ResponseEntity.ok(studentService.changeStatusOfStudent(id, status));
    }





}
