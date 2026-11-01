package com.hanbugra.contactmessage.service;


import com.hanbugra.contactmessage.dto.ContactMessageRequest;
import com.hanbugra.contactmessage.dto.ContactMessageResponse;
import com.hanbugra.contactmessage.entity.ContactMessage;
import com.hanbugra.contactmessage.mapper.ContactMessageMapper;
import com.hanbugra.contactmessage.messages.Messages;
import com.hanbugra.contactmessage.repository.ContactMessageRepository;

import com.hanbugra.exception.ConflictException;
import com.hanbugra.exception.ResourceNotFoundException;

import com.hanbugra.payload.response.ResponseMessage;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContactMessageService {

    private final ContactMessageRepository contactMessageRepository;
    private final ContactMessageMapper contactMessageMapper;

    public ResponseMessage<ContactMessageResponse> save(ContactMessageRequest contactMessageRequest) {

        final ContactMessage contactMessage = contactMessageMapper.requestToContactMessage(contactMessageRequest);

        final ContactMessage savedData = contactMessageRepository.save(contactMessage);

        return ResponseMessage.<ContactMessageResponse>builder()
                .message("Contact Message Created Successfull")
                .httpStatus(HttpStatus.CREATED) //201
                .object(contactMessageMapper.contactMessageToResponse(savedData))
                .build();
    }

    public Page<ContactMessageResponse> getAll(Pageable pageable) {
        return contactMessageRepository.findAll(pageable).map(contactMessageMapper::contactMessageToResponse);
    }

    public Page<ContactMessageResponse> searchByEmail(String email, Pageable pageable) {
        return contactMessageRepository.findByEmail(email, pageable).map(contactMessageMapper::contactMessageToResponse);
    }

    public Page<ContactMessageResponse> searchBySubject(String subject, Pageable pageable) {
        return contactMessageRepository.findBySubject(subject, pageable).map(contactMessageMapper::contactMessageToResponse);
    }

    public List<ContactMessageResponse> searchByDateBetween(String beginDateString, String endDateString) {

        try {

            LocalDate beginDate = LocalDate.parse(beginDateString);
            LocalDate endDate = LocalDate.parse(endDateString);

            LocalDateTime startDateTime = beginDate.atStartOfDay();
            LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

            List<ContactMessage> rawMessages = contactMessageRepository.findByDateTimeBetween(startDateTime, endDateTime);

            return rawMessages.stream().
                    map(contactMessageMapper::contactMessageToResponse).
                    collect(Collectors.toList());

        } catch (DateTimeParseException e) {
            throw new ConflictException(Messages.WRONG_DATE_FORMAT);
        }
    }

    public String deleteById(Long id) {
        getContactMessageById(id);
        contactMessageRepository.deleteById(id);
        return Messages.CONTACT_MESSAGE_DELETED_SUCCESSFULLY;
    }

    public ContactMessage getContactMessageById(Long id) {
        return contactMessageRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException(Messages.NOT_FOUND_MESSAGE)
        );
    }

    public ContactMessageResponse getContactMessageResponseById(Long id) {
        ContactMessage contactMessage = getContactMessageById(id);
        return contactMessageMapper.contactMessageToResponse(contactMessage);
    }

}

