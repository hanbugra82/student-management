package com.hanbugra.service.user;

import com.hanbugra.entity.concretes.user.UserRole;
import com.hanbugra.entity.enums.RoleType;

import com.hanbugra.exception.ResourceNotFoundException;
import com.hanbugra.messages.ErrorMessages;
import com.hanbugra.repository.user.UserRoleRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.util.List;


@Service
@RequiredArgsConstructor
public class UserRoleService {

    private final UserRoleRepository userRoleRepository;

    @Cacheable(value = "userRoles", key = "#roleType")
    public UserRole getUserRole(RoleType roleType) {
        return userRoleRepository.findByRoleType(roleType)
                .orElseThrow(() ->
                        new ResourceNotFoundException(ErrorMessages.ROLE_NOT_FOUND_MESSAGE));
    }

    @Cacheable(value = "allUserRoles")
    public List<UserRole> getAllUserRoles() {
        return userRoleRepository.findAll();
    }

}
