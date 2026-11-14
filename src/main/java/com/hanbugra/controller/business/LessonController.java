package com.hanbugra.controller.business;

import com.hanbugra.entity.concretes.business.Lesson;
import com.hanbugra.payload.request.business.LessonRequest;
import com.hanbugra.payload.response.ResponseMessage;
import com.hanbugra.payload.response.business.LessonResponse;
import com.hanbugra.service.business.LessonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/lessons")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService lessonService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<ResponseMessage<LessonResponse>> saveLesson(@RequestBody @Valid LessonRequest lessonRequest) {
        return ResponseEntity.ok(lessonService.saveLesson(lessonRequest));
    }


    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<ResponseMessage<?>> deleteLesson(@PathVariable Long id) {
        return ResponseEntity.ok(lessonService.deleteLesson(id));
    }


    @GetMapping("/search")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<ResponseMessage<LessonResponse>> getLessonByLessonName(
            @RequestParam(name = "name") String lessonName) {
        return ResponseEntity.ok(lessonService.getLessonByLessonName(lessonName));
    }


    @GetMapping("/page")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<Page<LessonResponse>> findLessonByPage(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sort", defaultValue = "lessonName") String sort,
            @RequestParam(value = "type", defaultValue = "desc") String type
    ) {
        return ResponseEntity.ok(lessonService.findLessonByPage(page, size, sort, type));
    }


    @GetMapping("/by-ids")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<Set<Lesson>> getAllLessonByLessonId(
            @RequestParam(name = "lessonIds") Set<Long> idSet) {
        return ResponseEntity.ok(lessonService.getLessonByLessonIdSet(idSet));
    }


    @PutMapping("/{lessonId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<LessonResponse> updateLessonById(
            @PathVariable Long lessonId,
            @RequestBody @Valid LessonRequest lessonRequest) {
        return ResponseEntity.ok(lessonService.updateLessonById(lessonId, lessonRequest));
    }
}
