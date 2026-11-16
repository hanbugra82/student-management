package com.hanbugra.controller.business;

import com.hanbugra.payload.request.business.MeetRequest;
import com.hanbugra.payload.response.ResponseMessage;
import com.hanbugra.payload.response.business.MeetResponse;
import com.hanbugra.service.business.MeetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/meets")
@RequiredArgsConstructor
public class MeetController {

    private final MeetService meetService;


    @PostMapping
    @PreAuthorize("hasAnyAuthority('TEACHER')")
    public ResponseEntity<ResponseMessage<MeetResponse>> saveMeet(
            @RequestBody @Valid MeetRequest meetRequest) {
        return ResponseEntity.ok(meetService.saveMeet(meetRequest));
    }


    @GetMapping("/{meetId}")
    @PreAuthorize("hasAnyAuthority('ADMIN')")
    public ResponseEntity<ResponseMessage<MeetResponse>> getMeetById(@PathVariable Long meetId) {
        return ResponseEntity.ok(meetService.getMeetById(meetId));
    }


    @GetMapping("/page")
    @PreAuthorize("hasAnyAuthority('ADMIN')")
    public ResponseEntity<Page<MeetResponse>> getAllMeetByPage(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(meetService.getAllMeetByPage(page, size));
    }


    @GetMapping("/me/teacher/page")
    @PreAuthorize("hasAnyAuthority('TEACHER')")
    public ResponseEntity<Page<MeetResponse>> getAllMeetByTeacher(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(meetService.getAllMeetByTeacher(page, size));
    }


    @GetMapping("/me/student")
    @PreAuthorize("hasAnyAuthority('STUDENT')")
    public ResponseEntity<List<MeetResponse>> getAllMeetByStudent() {
        return ResponseEntity.ok(meetService.getAllMeetByStudent());
    }


    @PutMapping("/{meetId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    public ResponseEntity<ResponseMessage<MeetResponse>> updateMeetById(
            @RequestBody @Valid MeetRequest meetRequest,
            @PathVariable Long meetId) {
        return ResponseEntity.ok(meetService.updateMeet(meetRequest, meetId));
    }


    @DeleteMapping("/{meetId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    public ResponseEntity<ResponseMessage<?>> delete(
            @PathVariable Long meetId) {
        return ResponseEntity.ok(meetService.delete(meetId));
    }


}
