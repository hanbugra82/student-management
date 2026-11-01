package com.hanbugra.service.validator;

import com.hanbugra.entity.concretes.user.User;
import com.hanbugra.exception.ConflictException;
import com.hanbugra.messages.ErrorMessages;
import com.hanbugra.payload.request.abstracts.AbstractUserRequest;
import com.hanbugra.repository.user.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class UniquePropertyValidator {

    private final UserRepository userRepository;

    public void checkDuplicate(String username, String ssn, String phone, String email) {

        if (username != null && userRepository.existsByUsername(username)) {
            throw new ConflictException(
                    String.format(ErrorMessages.USERNAME_ALREADY_REGISTERED_MESSAGE, username)
            );
        }

        if (ssn != null && userRepository.existsBySsn(ssn)) {
            throw new ConflictException(
                    String.format(ErrorMessages.SSN_ALREADY_REGISTERED_MESSAGE, ssn)
            );
        }

        if (phone != null && userRepository.existsByPhoneNumber(phone)) {
            throw new ConflictException(
                    String.format(ErrorMessages.PHONE_NUMBER_ALREADY_REGISTERED_MESSAGE, phone)
            );
        }

        if (email != null && userRepository.existsByEmail(email)) {
            throw new ConflictException(
                    String.format(ErrorMessages.EMAIL_ALREADY_REGISTERED_MESSAGE, email)
            );
        }
    }

    public void checkUniqueProperties(User user, AbstractUserRequest request) {

        String updatedUsername = null;
        String updatedSsn = null;
        String updatedPhone = null;
        String updatedEmail = null;

        boolean isChanged = false;

        if (!user.getUsername().equalsIgnoreCase(request.getUsername())) {
            updatedUsername = request.getUsername();
            isChanged = true;
        }

        if (!user.getSsn().equalsIgnoreCase(request.getSsn())) {
            updatedSsn = request.getSsn();
            isChanged = true;
        }

        if (!user.getPhoneNumber().equalsIgnoreCase(request.getPhoneNumber())) {
            updatedPhone = request.getPhoneNumber();
            isChanged = true;
        }

        if (!user.getEmail().equalsIgnoreCase(request.getEmail())) {
            updatedEmail = request.getEmail();
            isChanged = true;
        }

        if (isChanged) {
            checkDuplicate(updatedUsername, updatedSsn, updatedPhone, updatedEmail);
        }
    }
}
