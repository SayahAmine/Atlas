package com.atlas.category.dto;


import com.atlas.category.domain.Category;
import com.atlas.category.dto.CategoryResponse;

import java.util.Collections;
import java.util.List;

public final class CategoryMapper {

    private CategoryMapper() {
        // utility class
    }

    public static CategoryResponse toResponse(Category category) {
        if (category == null) {
            return null;
        }

        Category parent = category.getParent();

        List<CategoryResponse.CategorySummary> children =
                category.getChildren() == null
                        ? Collections.emptyList()
                        : category.getChildren().stream()
                        .map(child -> new CategoryResponse.CategorySummary(child.getId(), child.getName()))
                        .toList();

        return new CategoryResponse(
                category.getId(),
                category.getCreatedAt(),
                category.getUpdatedAt(),
                category.getName(),
                category.getDescription(),
                parent != null ? parent.getId() : null,
                parent != null ? parent.getName() : null,
                children
        );
    }
}