package com.atlas.User.dto.mapper;

import com.atlas.User.domain.User;
import com.atlas.User.dto.response.UserResponse;

public final class UserMapper {

    private UserMapper() {
        // utility class
    }

    public static UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        return new UserResponse(

                user.getId(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.getUsername(),
                user.getFullName(),
                user.getRole(),
                user.getActive()
        );
    }
}