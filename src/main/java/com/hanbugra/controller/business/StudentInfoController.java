package com.hanbugra.controller.business;

import com.hanbugra.payload.request.business.StudentInfoRequest;
import com.hanbugra.payload.request.business.UpdateStudentInfoRequest;
import com.hanbugra.payload.response.ResponseMessage;
import com.hanbugra.payload.response.business.StudentInfoResponse;
import com.hanbugra.service.business.StudentInfoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/studentInfo")
@RequiredArgsConstructor
public class StudentInfoController {

    private final StudentInfoService studentInfoService;


    @PostMapping("/save")
    @PreAuthorize("hasAnyAuthority('TEACHER')")
    public ResponseEntity<ResponseMessage<StudentInfoResponse>> saveStudentInfo(
            @RequestBody @Valid StudentInfoRequest studentInfoRequest) {
        return ResponseEntity.ok(studentInfoService.saveStudentInfo(studentInfoRequest));
    }


    @DeleteMapping("/delete/{studentInfoId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    public ResponseEntity<ResponseMessage<?>> deleteById(@PathVariable Long studentInfoId) {
        return ResponseEntity.ok(studentInfoService.deleteById(studentInfoId));
    }


    @PutMapping("/update/{studentInfoId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    public ResponseEntity<ResponseMessage<StudentInfoResponse>> update(
            @RequestBody @Valid UpdateStudentInfoRequest studentInfoRequest,
            @PathVariable Long studentInfoId) {
        return ResponseEntity.ok(studentInfoService.update(studentInfoRequest, studentInfoId));
    }


    @GetMapping("/getAllForTeacher")
    @PreAuthorize("hasAnyAuthority('TEACHER')")
    public ResponseEntity<Page<StudentInfoResponse>> getAllForTeacher(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(studentInfoService.getAllForTeacher(page, size));
    }


    @GetMapping("/getAllForStudent")
    @PreAuthorize("hasAnyAuthority('STUDENT')")
    public ResponseEntity<Page<StudentInfoResponse>> getAllForStudent(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(studentInfoService.getAllForStudent(page, size));
    }


    @GetMapping("/getAllStudentInfoByPage")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<Page<StudentInfoResponse>> getAllStudentInfoByPage(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sort", defaultValue = "id") String sort,
            @RequestParam(value = "type", defaultValue = "desc") String type
    ) {
        return ResponseEntity.ok(studentInfoService.getAllStudentInfoByPage(page, size, sort, type));
    }

}
