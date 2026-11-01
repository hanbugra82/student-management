package com.hanbugra.service.helper;


import com.hanbugra.entity.concretes.user.User;
import com.hanbugra.entity.enums.RoleType;
import com.hanbugra.exception.BadRequestException;
import com.hanbugra.exception.ResourceNotFoundException;
import com.hanbugra.messages.ErrorMessages;
import com.hanbugra.repository.user.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class MethodHelper {

    private final UserRepository userRepository;

    public User getUserById(Long userId) {
        return userRepository.findById(userId).orElseThrow(() ->
                new ResourceNotFoundException(String.format(ErrorMessages.USER_NOT_FOUND_WITH_ID_MESSAGE, userId)));
    }

    public void checkBuiltIn(User user) {
        if (Boolean.TRUE.equals(user.getBuiltIn())) {
            throw new BadRequestException(ErrorMessages.NOT_PERMITTED_METHOD_MESSAGE);
        }
    }

    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username).orElseThrow(() ->
                new ResourceNotFoundException(String.format(ErrorMessages.USER_NOT_FOUND_WITH_USERNAME_MESSAGE, username))
        );
    }

    public void checkAdvisor(User user) {
        if (Boolean.FALSE.equals(user.getIsAdvisor())) {
            throw new BadRequestException(String.format(ErrorMessages.ADVISOR_TEACHER_NOT_FOUND_MESSAGE, user.getId()));
        }
    }

    public void checkRole(User user, RoleType roleType) {
        if (user.getUserRole() == null || !user.getUserRole().getRoleType().equals(roleType)) {
            throw new ResourceNotFoundException(
                    String.format(ErrorMessages.USER_DOES_NOT_HAVE_ROLE_MESSAGE, user.getId(), roleType)
            );
        }
    }
}