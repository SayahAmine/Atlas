package com.atlas.User.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.atlas.User.domain.User;
import com.atlas.User.dto.request.PasswordResetRequest;
import com.atlas.User.dto.request.SetRoleRequest;
import com.atlas.User.dto.request.UserRequest;
import com.atlas.User.dto.response.UserResponse;
import com.atlas.User.service.IUserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final IUserService userService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<List<User>> findAll() {
        var users = userService.findAll();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<User> findById(@PathVariable UUID id) {
        var user = userService.findById(id);
        return ResponseEntity.ok(user);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<UserResponse> create(@Valid @RequestBody UserRequest userRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(userRequest));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public UserResponse update(@PathVariable UUID id, @Valid @RequestBody UserRequest userRequest) {
        return userService.updateUser(id,userRequest);
    }

    // CHANGED: previously took a full UserRequest (username/password/fullName/role)
    // just to read the role field. Now takes a SetRoleRequest with just the role.
    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public UserResponse updateRole(@PathVariable UUID id, @Valid @RequestBody SetRoleRequest request) {
        return userService.setRole(id, request.role());
    }

    // NEW: lets SUPER_ADMIN/ADMIN reset a user's password without knowing the old one.
    @PatchMapping("/{id}/password")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<Void> resetPassword(@PathVariable UUID id, @Valid @RequestBody PasswordResetRequest request) {
        userService.resetPassword(id, request.newPassword());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public User deactivate(@PathVariable UUID id) {
        return userService.deactivateUser(id);
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public User activate(@PathVariable UUID id) {
        return userService.activateUser(id);
    }
}