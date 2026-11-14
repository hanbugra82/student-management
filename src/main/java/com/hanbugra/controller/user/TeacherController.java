package com.hanbugra.controller.user;

import com.hanbugra.payload.request.business.ChooseLessonProgramWithId;
import com.hanbugra.payload.request.user.TeacherRequest;
import com.hanbugra.payload.response.ResponseMessage;
import com.hanbugra.payload.response.user.StudentResponse;
import com.hanbugra.payload.response.user.TeacherResponse;
import com.hanbugra.payload.response.user.UserResponse;
import com.hanbugra.service.user.TeacherService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/teachers")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN')")
    public ResponseEntity<ResponseMessage<TeacherResponse>> saveTeacher(
            @RequestBody @Valid TeacherRequest teacherRequest) {
        return ResponseEntity.ok(teacherService.saveTeacher(teacherRequest));
    }

    @GetMapping("/advisor/students")
    @PreAuthorize("hasAnyAuthority('TEACHER')")
    public ResponseEntity<List<StudentResponse>> getAllStudentByAdvisorUsername(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");

        return ResponseEntity.ok(teacherService.getAllStudentByAdvisorUsername(username));

    }


    @PutMapping("/{userId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<ResponseMessage<TeacherResponse>> updateTeacherForManagers(
            @RequestBody @Valid TeacherRequest teacherRequest,
            @PathVariable Long userId) {
        return ResponseEntity.ok(teacherService.updateTeacherForManagers(teacherRequest, userId));
    }


    @PatchMapping("/{teacherId}/advisor")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<ResponseMessage<UserResponse>> saveAdvisorTeacher(@PathVariable Long teacherId) {
        return ResponseEntity.ok(teacherService.saveAdvisorTeacher(teacherId));
    }


    @DeleteMapping("/{id}/advisor")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<ResponseMessage<UserResponse>> deleteAdvisorTeacherById(@PathVariable Long id) {
        return ResponseEntity.ok(teacherService.deleteAdvisorTeacherById(id));
    }


    @GetMapping("/advisors")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<List<UserResponse>> getAllAdvisorTeacher() {
        return ResponseEntity.ok(teacherService.getAllAdvisorTeacher());
    }


    @PostMapping("/addLessonProgramToTeacher")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<ResponseMessage<TeacherResponse>> addLessonProgramToTeacher(
            @RequestBody @Valid ChooseLessonProgramWithId chooseLessonProgramWithId
    ) {
        return ResponseEntity.ok(teacherService.addLessonProgramToTeacher(chooseLessonProgramWithId));
    }

}
