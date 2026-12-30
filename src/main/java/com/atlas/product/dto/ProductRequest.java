package com.atlas.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import com.atlas.product.domain.Product;

import java.io.Serializable;
import java.util.UUID;


public record ProductRequest(
        @NotBlank String bareCode,
        @NotBlank String name,
        String description,
        @NotNull UUID categoryId,
        @NotNull UUID supplierId,
        @NotNull Product.Unit unit,
        @NotNull @Positive Double costPrice,
        @NotNull @Positive Double sellingPrice,
        @NotNull @PositiveOrZero Integer quantityInStock,
        @NotNull @Positive Integer minimumStock,
        @NotNull @Positive Integer maximumStock
) implements Serializable {
}