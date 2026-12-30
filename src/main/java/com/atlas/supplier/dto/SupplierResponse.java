package com.atlas.supplier.dto;

import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for {@link com.atlas.supplier.domaine.Supplier}
 */
public record SupplierResponse(
        @NotNull UUID id,
        @NotNull LocalDateTime createdAt,
        @NotNull LocalDateTime updatedAt,
        @NotNull String companyName,
        String contactPerson,
        @NotNull String phone,
        String email,
        String address
) implements Serializable {
}