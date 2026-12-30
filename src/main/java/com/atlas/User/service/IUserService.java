package com.atlas.User.service;

import com.atlas.User.domain.Role;
import com.atlas.User.domain.User;
import com.atlas.User.dto.request.UserRequest;
import com.atlas.User.dto.response.UserResponse;

import java.util.List;
import java.util.UUID;

public interface IUserService {

    List<User> findAll();
    User findById(UUID id);

    UserResponse createUser(UserRequest request);
    UserResponse updateUser(UUID id, UserRequest request);


    UserResponse setRole(UUID id, Role role);

    // NEW: admin-initiated password reset.
    void resetPassword(UUID id, String newPassword);

    User deactivateUser(UUID id);

    User activateUser(UUID id);

    User findByUserName(String username);
}
