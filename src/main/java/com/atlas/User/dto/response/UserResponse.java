package com.atlas.User.dto.response;

import com.atlas.User.domain.Role;
import com.atlas.User.domain.User;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for {@link User}
 */
public record UserResponse(

        UUID id,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,

        String username,

        String fullName,

        Role role,

        Boolean active

) implements Serializable {
}