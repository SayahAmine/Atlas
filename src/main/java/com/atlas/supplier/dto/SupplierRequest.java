package com.atlas.supplier.dto;

import jakarta.validation.constraints.NotBlank;
import com.atlas.supplier.domaine.Supplier;

import java.io.Serializable;

/**
 * DTO for {@link Supplier}
 */
public record SupplierRequest(
        @NotBlank String companyName,
        @NotBlank String contactPerson,
        @NotBlank String phone,
        @NotBlank String email,
        @NotBlank String address
) implements Serializable {
}
