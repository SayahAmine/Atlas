package com.atlas.product.dto;

import jakarta.validation.constraints.*;
import com.atlas.category.domain.Category;
import com.atlas.product.domain.Product;
import com.atlas.supplier.domaine.Supplier;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for {@link Product}
 */
public record ProductResponse(
        @NotNull UUID id,
        @NotNull LocalDateTime createdAt,
        @NotNull LocalDateTime updatedAt,
        @NotNull @NotEmpty @NotBlank String sku,
        @NotBlank String bareCode,
        @NotBlank String name,
        String description,
        @NotNull Category category,
        @NotNull Supplier supplier,
        @NotNull Product.Unit unit,
        @NotNull @Positive Double costPrice,
        @NotNull @Positive Double sellingPrice,
        @NotNull @PositiveOrZero Integer quantityInStock,
        @NotNull @Positive Integer minimumStock,
        @NotNull @Positive Integer maximumStock,
        @NotNull Boolean active
) implements Serializable {
}