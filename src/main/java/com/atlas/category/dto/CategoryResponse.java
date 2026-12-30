package com.atlas.category.dto;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * DTO for {@link com.atlas.category.domain.Category}

 */
public record CategoryResponse(
        UUID id,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        String name,
        String description,
        UUID parentId,
        String parentName,
        List<CategorySummary> children
) implements Serializable {

    public record CategorySummary(
            UUID id,
            String name
    ) implements Serializable {
    }
}
