package com.atlas.supplier.service;

import com.atlas.supplier.domaine.Supplier;
import com.atlas.supplier.dto.SupplierRequest;
import com.atlas.supplier.dto.SupplierResponse;

import java.util.List;
import java.util.UUID;

public interface ISupplierService {

    Supplier findById(UUID id);
    List<Supplier> findAll();

    SupplierResponse createSupplier(SupplierRequest request);
    SupplierResponse updateSupplier(UUID id,SupplierRequest request);

}
