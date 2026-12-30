package com.atlas.User.dto.request;

import jakarta.validation.constraints.NotBlank;

import java.io.Serializable;

/**
 * DTO for {@link com.atlas.User.domain.User}
 */
public record UserUpdateRequest(

        @NotBlank
        String username,

        @NotBlank
        String fullName

) implements Serializable {
}