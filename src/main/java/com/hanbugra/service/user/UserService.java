package com.hanbugra.service.user;

import com.hanbugra.entity.concretes.user.User;
import com.hanbugra.entity.enums.RoleType;
import com.hanbugra.exception.BadRequestException;
import com.hanbugra.exception.ResourceNotFoundException;
import com.hanbugra.messages.ErrorMessages;
import com.hanbugra.messages.SuccessMessages;
import com.hanbugra.payload.mappers.UserMapper;
import com.hanbugra.payload.request.user.UserRequest;
import com.hanbugra.payload.request.user.UserRequestWithoutPassword;
import com.hanbugra.payload.response.ResponseMessage;
import com.hanbugra.payload.response.abstracts.BaseUserResponse;
import com.hanbugra.payload.response.user.UserResponse;
import com.hanbugra.repository.user.UserRepository;
import com.hanbugra.service.helper.MethodHelper;
import com.hanbugra.service.helper.PageableHelper;
import com.hanbugra.service.validator.UniquePropertyValidator;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.WebRequest;

import java.util.List;
import java.util.Objects;

import static java.lang.Boolean.TRUE;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UniquePropertyValidator uniquePropertyValidator;
    private final UserMapper userMapper;
    private final UserRoleService userRoleService;
    private final PasswordEncoder passwordEncoder;
    private final PageableHelper pageableHelper;
    private final MethodHelper methodHelper;

    public ResponseMessage<UserResponse> saveUser(UserRequest userRequest, String userRole) {

        uniquePropertyValidator.checkDuplicate(
                userRequest.getUsername(),
                userRequest.getSsn(),
                userRequest.getPhoneNumber(),
                userRequest.getEmail()
        );

        User user = userMapper.mapUserRequestToUser(userRequest);

        assignRoleToUser(user, userRole, userRequest.getUsername());

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        if (user.getBuiltIn() == null) {
            user.setBuiltIn(Boolean.FALSE);
        }

        if (user.getIsAdvisor() == null) {
            user.setIsAdvisor(Boolean.FALSE);
        }

        User savedUser = userRepository.save(user);

        return ResponseMessage.<UserResponse>builder()
                .message(SuccessMessages.USER_SAVED_SUCCESSFULLY_MESSAGE)
                .httpStatus(HttpStatus.CREATED)
                .object(userMapper.mapUserToUserResponse(savedUser))
                .build();
    }

    private void assignRoleToUser(User user, String userRole, String username) {

        if (userRole.equalsIgnoreCase(RoleType.ADMIN.name()) ||
                userRole.equalsIgnoreCase(RoleType.ADMIN.getName())) {

            if (userRepository.existsByUserRole_RoleType(RoleType.ADMIN)) {
                throw new BadRequestException("There can only be one admin in the system!");
            }

            if (Objects.equals(username, "Admin")) {
                user.setBuiltIn(TRUE);
            }

            user.setUserRole(userRoleService.getUserRole(RoleType.ADMIN));
            return;
        }

        if (userRole.equalsIgnoreCase(RoleType.MANAGER.name()) ||
                userRole.equalsIgnoreCase(RoleType.MANAGER.getName())) {

            //--Sistemde ikinci Manager olusturulamaz
            if (userRepository.existsByUserRole_RoleType(RoleType.MANAGER)) {
                throw new BadRequestException("There can only be one manager in the system!");
            }

            user.setUserRole(userRoleService.getUserRole(RoleType.MANAGER));
            return;
        }

        if (userRole.equalsIgnoreCase(RoleType.ASSISTANT_MANAGER.name()) ||
                userRole.equalsIgnoreCase(RoleType.ASSISTANT_MANAGER.getName())) {
            user.setUserRole(userRoleService.getUserRole(RoleType.ASSISTANT_MANAGER));
            return;
        }

        if (userRole.equalsIgnoreCase(RoleType.TEACHER.name()) ||
                userRole.equalsIgnoreCase(RoleType.TEACHER.getName())) {
            user.setUserRole(userRoleService.getUserRole(RoleType.TEACHER));
            return;
        }

        if (userRole.equalsIgnoreCase(RoleType.STUDENT.name()) ||
                userRole.equalsIgnoreCase(RoleType.STUDENT.getName())) {

            user.setUserRole(userRoleService.getUserRole(RoleType.STUDENT));

            if (user.getStudentNumber() == null) {
                user.setStudentNumber(userRepository.getMaxStudentNumber() + 1);
            }

            return;
        }

        throw new ResourceNotFoundException(ErrorMessages.ROLE_NOT_FOUND_MESSAGE);

    }

    public Page<UserResponse> getUsersByPage(int page, int size, String sort, String type, String userRole) {

        Pageable pageable = pageableHelper.getPageableWithProperties(page, size, sort, type);

        return userRepository.findByUserRole_RoleName(userRole, pageable)
                .map(userMapper::mapUserToUserResponse);
    }

    public ResponseMessage<BaseUserResponse> getUserById(Long userId) {

        User user = methodHelper.getUserById(userId);

        BaseUserResponse response;

        switch (user.getUserRole().getRoleType()) {
            case STUDENT -> response = userMapper.mapUserToStudentResponse(user);
            case TEACHER -> response = userMapper.mapUserToTeacherResponse(user);
            default -> response = userMapper.mapUserToUserResponse(user);
        }

        return ResponseMessage.<BaseUserResponse>builder()
                .message(SuccessMessages.USER_FOUND_SUCCESSFULLY_MESSAGE)
                .httpStatus(HttpStatus.OK)
                .object(response)
                .build();

    }

    public String deleteUserById(Long userId, HttpServletRequest request) {

        User targetUser = methodHelper.getUserById(userId);

        User authenticatedUser = getAuthenticatedUser(request);

        methodHelper.checkBuiltIn(targetUser);

        boolean canDelete = isCanDelete(authenticatedUser, targetUser);

        if (canDelete) {
            userRepository.delete(targetUser);
            return SuccessMessages.USER_DELETED_SUCCESSFULLY_MESSAGE;
        }

        throw new BadRequestException(ErrorMessages.NOT_PERMITTED_METHOD_MESSAGE);

    }

    private static boolean isCanDelete(User authenticatedUser, User targetUser) {
        RoleType authenticatedRole = authenticatedUser.getUserRole().getRoleType();
        RoleType targetRole = targetUser.getUserRole().getRoleType();

        return switch (authenticatedRole) {
            case ADMIN -> true;
            case MANAGER -> targetRole == RoleType.ASSISTANT_MANAGER
                    || targetRole == RoleType.TEACHER
                    || targetRole == RoleType.STUDENT;
            case ASSISTANT_MANAGER -> targetRole == RoleType.TEACHER
                    || targetRole == RoleType.STUDENT;
            default -> false;
        };
    }

    public ResponseMessage<BaseUserResponse> updateUser(
            UserRequest userRequest, Long userId, HttpServletRequest request
    ) {

        User targetUser = methodHelper.getUserById(userId);

        User authenticatedUser = getAuthenticatedUser(request);

        methodHelper.checkBuiltIn(targetUser);

        validateUpdatePermission(authenticatedUser, targetUser);

        uniquePropertyValidator.checkUniqueProperties(targetUser, userRequest);

        User updatedUser = userMapper.mapUserRequestToUpdatedUser(userRequest, userId);

        updatedUser.setBuiltIn(targetUser.getBuiltIn());

        updatedUser.setUserRole(targetUser.getUserRole());

        updatedUser.setIsAdvisor(targetUser.getIsAdvisor());

        updatedUser.setAdvisorTeacherId(targetUser.getAdvisorTeacherId());

        updatedUser.setStudentNumber(targetUser.getStudentNumber());

        updatedUser.setMotherName(targetUser.getMotherName());

        updatedUser.setFatherName(targetUser.getFatherName());

        updatedUser.setIsActive(targetUser.getIsActive());

        updatedUser.setLessonProgramList(targetUser.getLessonProgramList());

        updatedUser.setMeetList(targetUser.getMeetList());

        updatedUser.setStudentInfos(targetUser.getStudentInfos());

        if (userRequest.getPassword() != null && !userRequest.getPassword().trim().isEmpty()) {
            updatedUser.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        } else {
            updatedUser.setPassword(targetUser.getPassword());
        }

        User savedUser = userRepository.save(updatedUser);

        BaseUserResponse response;

        switch (savedUser.getUserRole().getRoleType()) {
            case STUDENT -> response = userMapper.mapUserToStudentResponse(savedUser);
            case TEACHER -> response = userMapper.mapUserToTeacherResponse(savedUser);
            default -> response = userMapper.mapUserToUserResponse(savedUser);
        }

        return ResponseMessage.<BaseUserResponse>builder()
                .message(SuccessMessages.USER_UPDATED_SUCCESSFULLY_MESSAGE)
                .httpStatus(HttpStatus.OK)
                .object(response)
                .build();
    }

    public ResponseEntity<String> updateUserForUsers(
            UserRequestWithoutPassword userRequest,
            HttpServletRequest request
    ){
        String username = (String) request.getAttribute("username");

        User user = methodHelper.getUserByUsername(username);

        methodHelper.checkBuiltIn(user);

        uniquePropertyValidator.checkUniqueProperties(user, userRequest);

        user.setUsername(userRequest.getUsername());
        user.setBirthDay(userRequest.getBirthDay());
        user.setEmail(userRequest.getEmail());
        user.setPhoneNumber(userRequest.getPhoneNumber());
        user.setBirthPlace(userRequest.getBirthPlace());
        user.setGender(userRequest.getGender());
        user.setName(userRequest.getName());
        user.setSurname(userRequest.getSurname());
        user.setSsn(userRequest.getSsn());

        userRepository.save(user);

        return ResponseEntity.ok(SuccessMessages.USER_UPDATED_SUCCESSFULLY_MESSAGE);

    }

    public List<UserResponse> getUserByName(String name) {
        return userRepository.findByNameContaining(name)
                .stream()
                .map(userMapper::mapUserToUserResponse)
                .toList();
    }

    public long countAllAdmins() {
        return userRepository.countByUserRole_RoleType(RoleType.ADMIN);
    }

    public User getTeacherByUsername(String teacherUsername) {
        User teacher = methodHelper.getUserByUsername(teacherUsername);
        methodHelper.checkRole(teacher, RoleType.TEACHER);
        return teacher;
    }

    public User getUserByUserId(Long userId) {
        return methodHelper.getUserById(userId);
    }

    public List<User> getStudentById(Long[] studentIds) {
        List<User> students = userRepository.findAllByIdIn(studentIds);

        students.forEach(student -> methodHelper.checkRole(student, RoleType.STUDENT));
        return students;
    }

    private User getAuthenticatedUser(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        return methodHelper.getUserByUsername(username);
    }

    private void validateUpdatePermission(User authenticatedUser, User targetUser) {

        RoleType authenticatedRole = authenticatedUser.getUserRole().getRoleType();

        RoleType targetRole = targetUser.getUserRole().getRoleType();

        if (authenticatedRole == RoleType.ADMIN) {
            return;
        }

        if (authenticatedRole == RoleType.MANAGER &&
                (targetRole == RoleType.ASSISTANT_MANAGER ||
                        targetRole == RoleType.TEACHER ||
                        targetRole == RoleType.STUDENT)) {
            return;
        }

        if (authenticatedRole == RoleType.ASSISTANT_MANAGER &&
                (targetRole == RoleType.TEACHER ||
                        targetRole == RoleType.STUDENT)) {
            return;
        }

        throw new BadRequestException(ErrorMessages.NOT_PERMITTED_METHOD_MESSAGE);

    }
}
