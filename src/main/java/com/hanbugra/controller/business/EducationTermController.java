package com.hanbugra.controller.business;

import com.hanbugra.payload.request.business.EducationTermRequest;
import com.hanbugra.payload.response.ResponseMessage;
import com.hanbugra.payload.response.business.EducationTermResponse;
import com.hanbugra.service.business.EducationTermService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/education-terms")
@RequiredArgsConstructor
public class EducationTermController {

    private final EducationTermService educationTermService;


    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    public ResponseEntity<ResponseMessage<EducationTermResponse>> saveEducationTerm(
            @RequestBody @Valid EducationTermRequest educationTermRequest) {
        return ResponseEntity.ok(educationTermService.saveEducationTerm(educationTermRequest));
    }


    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER', 'TEACHER')")
    public ResponseEntity<EducationTermResponse> getEducationTermById(@PathVariable Long id) {
        return ResponseEntity.ok(educationTermService.getEducationTermResponseById(id));
    }


    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    public ResponseEntity<ResponseMessage<EducationTermResponse>> updateEducationTerm(
            @PathVariable Long id,
            @RequestBody @Valid EducationTermRequest educationTermRequest) {
        return ResponseEntity.ok(educationTermService.updateEducationTerm(id, educationTermRequest));
    }


    @GetMapping("/all")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER', 'TEACHER', 'STUDENT')")
    public ResponseEntity<List<EducationTermResponse>> getAllEducationTerms() {
        return ResponseEntity.ok(educationTermService.getAllEducationTerms());
    }


    @GetMapping("/search")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER', 'TEACHER')")
    public ResponseEntity<Page<EducationTermResponse>> getAllEducationTermsByPage(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sort", defaultValue = "startDate") String sort,
            @RequestParam(value = "type", defaultValue = "desc") String type
    ) {
        return ResponseEntity.ok(educationTermService.getAllEducationTermsByPage(page, size, sort, type));
    }


    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<ResponseMessage<?>> deleteEducationTermById(@PathVariable Long id) {
        return ResponseEntity.ok(educationTermService.deleteEducationTermById(id));
    }

}
