package com.atlas.supplier.service;


import lombok.RequiredArgsConstructor;
import com.atlas.supplier.domaine.Supplier;
import com.atlas.supplier.dto.SupplierMapper;
import com.atlas.supplier.dto.SupplierRequest;
import com.atlas.supplier.dto.SupplierResponse;
import com.atlas.supplier.repository.SupplierRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupplierServiceImpl implements ISupplierService{

    private final SupplierRepository supplierRepository;

    ///FIND METHODS
    @Override
    public List<Supplier> findAll(){
        return supplierRepository.findAll();
    }

    @Override
    public Supplier findById(UUID id){
        return supplierRepository.findById(id).orElseThrow(() ->
                new RuntimeException("supplier not found with id " + id));
    }

    @Override
    public SupplierResponse createSupplier(SupplierRequest request) {
        Supplier supplier = new Supplier();
        supplier.setCompanyName(request.companyName());
        supplier.setContactPerson(request.contactPerson());
        supplier.setPhone(request.phone());
        supplier.setEmail(request.email());
        supplier.setAddress(request.address());

        Supplier saved = save(supplier);
        return SupplierMapper.toResponse(saved);
    }

    @Override
    public SupplierResponse updateSupplier(UUID id, SupplierRequest request) {
        Supplier supplier = findById(id);

        supplier.setCompanyName(request.companyName());
        supplier.setContactPerson(request.contactPerson());
        supplier.setPhone(request.phone());
        supplier.setEmail(request.email());
        supplier.setAddress(request.address());

        Supplier saved = save(supplier);
        return SupplierMapper.toResponse(saved);
    }

    private Supplier save(Supplier supplier) {
        Supplier saved = supplierRepository.save(supplier);
        UUID savedId = saved.getId();
        if (savedId == null) {
            throw new IllegalStateException("Saved supplier has no ID");
        }
        return findById(savedId);
    }
}
