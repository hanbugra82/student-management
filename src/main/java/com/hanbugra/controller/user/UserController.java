package com.hanbugra.controller.user;

import com.hanbugra.payload.request.user.UserRequest;
import com.hanbugra.payload.request.user.UserRequestWithoutPassword;
import com.hanbugra.payload.response.ResponseMessage;
import com.hanbugra.payload.response.abstracts.BaseUserResponse;
import com.hanbugra.payload.response.user.UserResponse;
import com.hanbugra.service.user.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/{userRole}")
    @PreAuthorize("hasAnyAuthority('ADMIN')")
    public ResponseEntity<ResponseMessage<UserResponse>> create( @RequestBody @Valid UserRequest userRequest, @PathVariable String userRole ) {
        return ResponseEntity.ok(userService.saveUser(userRequest, userRole));
    }

    @GetMapping("/{userRole}/page")
    @PreAuthorize("hasAnyAuthority('ADMIN')")
    public ResponseEntity<Page<UserResponse>> getByPage(
            @PathVariable String userRole,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sort", defaultValue = "name") String sort,
            @RequestParam(value = "type", defaultValue = "desc") String type
    ) {

        return ResponseEntity.ok(userService.getUsersByPage(page, size, sort, type, userRole));

    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    public ResponseEntity<ResponseMessage<BaseUserResponse>> getById(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<String> delete( @PathVariable Long id, HttpServletRequest request) {
        return ResponseEntity.ok(userService.deleteUserById(id, request));
    }

    @PutMapping("/{userId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<ResponseMessage<BaseUserResponse>> updateAdminDeanViceDean( @RequestBody @Valid UserRequest userRequest, @PathVariable Long userId, HttpServletRequest request) {
        return ResponseEntity.ok(userService.updateUser(userRequest, userId, request));
    }

    @PatchMapping("/me")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER', 'TEACHER', 'STUDENT')")
    public ResponseEntity<String> updateSelf( @RequestBody @Valid UserRequestWithoutPassword userRequest, HttpServletRequest request) {
        return userService.updateUserForUsers(userRequest, request);
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER', 'ASSISTANT_MANAGER')")
    public ResponseEntity<Page<UserResponse>> searchByName(
            @RequestParam(name = "name") String userName,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {

        List<UserResponse> usersList = userService.getUserByName(userName);

        PageRequest pageRequest = PageRequest.of(page, size);

        long offset = pageRequest.getOffset();
        List<UserResponse> pageContent;

        if (offset >= usersList.size()) {
            pageContent = List.of();
        } else {
            int start = (int) offset;
            int end = (int) Math.min(offset + pageRequest.getPageSize(), usersList.size());
            pageContent = usersList.subList(start, end);
        }

        Page<UserResponse> usersPage = new PageImpl<>(pageContent, pageRequest, usersList.size());

        return ResponseEntity.ok(usersPage);

    }

}
