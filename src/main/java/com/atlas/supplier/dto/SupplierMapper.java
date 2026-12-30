package com.atlas.supplier.dto;

import com.atlas.supplier.domaine.Supplier;

public final class SupplierMapper {

    private SupplierMapper(){

    }

    public static SupplierResponse toResponse(Supplier supplier){
        if(supplier == null){
            return null;
        }
        return new SupplierResponse(
                supplier.getId(),
                supplier.getCreatedAt(),
                supplier.getUpdatedAt(),
                supplier.getCompanyName(),
                supplier.getContactPerson(),
                supplier.getPhone(),
                supplier.getEmail(),
                supplier.getAddress()
        );
    }
}
