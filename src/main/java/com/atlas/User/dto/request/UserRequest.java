package com.atlas.User.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.atlas.User.domain.Role;

import java.io.Serializable;

/**
 * DTO for {@link com.atlas.User.domain.User}
 */
public record UserRequest(

        @NotBlank String username,

        @NotBlank
        @Size(min = 8)
        String passwordHash,

        @NotBlank
        String fullName,

        Role role

) implements Serializable {
}