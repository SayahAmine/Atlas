package com.atlas.User.dto.request;

import jakarta.validation.constraints.NotNull;
import com.atlas.User.domain.Role;

public record SetRoleRequest(

        @NotNull
        Role role

) {
}