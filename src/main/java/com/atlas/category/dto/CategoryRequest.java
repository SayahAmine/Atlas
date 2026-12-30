package com.atlas.category.dto;

import com.atlas.category.domain.Category;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link Category}
 */
public record CategoryRequest(
        String name,
        String description,
        UUID parentId
) implements Serializable {
}