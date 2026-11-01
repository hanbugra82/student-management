package com.hanbugra.contactmessage.controller;

import com.hanbugra.contactmessage.dto.ContactMessageRequest;
import com.hanbugra.contactmessage.dto.ContactMessageResponse;
import com.hanbugra.contactmessage.service.ContactMessageService;
import com.hanbugra.payload.response.ResponseMessage;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/contact-messages")
@RequiredArgsConstructor
public class ContactMessageController {

    private final ContactMessageService contactMessageService;

    @PostMapping
    public ResponseEntity<ResponseMessage<ContactMessageResponse>> saveContact(@RequestBody @Valid ContactMessageRequest contactMessageRequest) {
        ResponseMessage<ContactMessageResponse> response = contactMessageService.save(contactMessageRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER')")
    public ResponseEntity<Page<ContactMessageResponse>> getAll(
            @PageableDefault(size = 10, page = 0, sort = "dateTime", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(contactMessageService.getAll(pageable));
    }

    @GetMapping("/search/email")
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER')")
    public ResponseEntity<Page<ContactMessageResponse>> searchByEmail(
            @RequestParam(value = "email") String email,
            @PageableDefault(size = 10, page = 0, sort = "dateTime", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(contactMessageService.searchByEmail(email, pageable));
    }

    @GetMapping("/search/subject")
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER')")
    public ResponseEntity<Page<ContactMessageResponse>> searchBySubject(
            @RequestParam(value = "subject") String subject,
            @PageableDefault(size = 10, page = 0, sort = "dateTime", direction = Sort.Direction.DESC) Pageable pageable
    ){
        return ResponseEntity.ok(contactMessageService.searchBySubject(subject, pageable));
    }

    @GetMapping("/search/date-between")
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER')")
    public ResponseEntity<List<ContactMessageResponse>> searchByDateBetween(
            @RequestParam(value = "beginDate") String beginDateString,
            @RequestParam(value = "endDate") String endDateString){

        List<ContactMessageResponse> contactMessages = contactMessageService.searchByDateBetween(beginDateString, endDateString);
        return ResponseEntity.ok(contactMessages);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER')")
    public ResponseEntity<ContactMessageResponse> getById(@PathVariable("id") Long id){

        return ResponseEntity.ok(contactMessageService.getContactMessageResponseById(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER','ASSISTANT_MANAGER')")
    public ResponseEntity<String> deleteById(@PathVariable("id") Long id){

        return ResponseEntity.ok(contactMessageService.deleteById(id));
    }

}
