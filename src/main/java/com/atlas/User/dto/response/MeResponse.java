package com.atlas.User.dto.response;

import com.atlas.User.domain.Role;

import java.util.List;
import java.util.UUID;


public record MeResponse(

        UUID id,
        String username,
        String fullName,
        Role role,
        Boolean active,
        List<String> permissions

) {
}
