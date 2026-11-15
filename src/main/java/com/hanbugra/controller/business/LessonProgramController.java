package com.hanbugra.controller.business;

import com.hanbugra.payload.request.business.LessonProgramRequest;
import com.hanbugra.payload.response.ResponseMessage;
import com.hanbugra.payload.response.business.LessonProgramResponse;
import com.hanbugra.service.business.LessonProgramService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/lesson-programs")
@RequiredArgsConstructor
public class LessonProgramController {

    private final LessonProgramService lessonProgramService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<ResponseMessage<LessonProgramResponse>> saveLessonProgram(
            @RequestBody @Valid LessonProgramRequest lessonProgramRequest) {
            return ResponseEntity.ok(lessonProgramService.saveLessonProgram(lessonProgramRequest));
    }


    @GetMapping("/all")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<List<LessonProgramResponse>> getAllLessonPrograms() {
        return ResponseEntity.ok(lessonProgramService.getAllLessonPrograms());
    }


    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<LessonProgramResponse> getLessonProgramById(@PathVariable Long id) {
        return ResponseEntity.ok(lessonProgramService.getLessonProgramById(id));
    }


    @GetMapping("/unassigned")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER', 'TEACHER', 'STUDENT')")
    public ResponseEntity<List<LessonProgramResponse>> getAllUnassigned() {
        return ResponseEntity.ok(lessonProgramService.getAllUnassigned());
    }


    @GetMapping("/assigned")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER', 'TEACHER', 'STUDENT')")
    public ResponseEntity<List<LessonProgramResponse>> getAllAssigned() {
        return ResponseEntity.ok(lessonProgramService.getAllAssigned());
    }


    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<ResponseMessage<?>> deleteById(@PathVariable Long id) {
        return ResponseEntity.ok(lessonProgramService.deleteById(id));
    }


    @GetMapping("/page")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER', 'TEACHER', 'STUDENT')")
    public ResponseEntity<Page<LessonProgramResponse>> getAllLessonProgramByPage(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sort", defaultValue = "id") String sort,
            @RequestParam(value = "type", defaultValue = "desc") String type) {

        return ResponseEntity.ok(lessonProgramService.getAllLessonProgramByPage(page, size, sort, type));
    }


    @GetMapping("/me")
    @PreAuthorize("hasAnyAuthority('TEACHER', 'STUDENT')")
    public ResponseEntity<Set<LessonProgramResponse>> getAllLessonProgramByLoggedUser() {
        return ResponseEntity.ok(lessonProgramService.getAllLessonProgramByUser());
    }

}
