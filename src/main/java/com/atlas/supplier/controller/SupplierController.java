package com.atlas.supplier.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.atlas.supplier.domaine.Supplier;
import com.atlas.supplier.dto.SupplierRequest;
import com.atlas.supplier.dto.SupplierResponse;
import com.atlas.supplier.service.ISupplierService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final ISupplierService supplierService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER')")
    public ResponseEntity<List<Supplier>> findAll() {
        var suppliers =  supplierService.findAll();
        return ResponseEntity.ok(suppliers);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER')")
    public ResponseEntity<Supplier> findById(@PathVariable UUID id) {
        var supplier = supplierService.findById(id);
        return ResponseEntity.ok(supplier);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER')")
    public ResponseEntity<SupplierResponse> createSupplier(@Valid @RequestBody SupplierRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(supplierService.createSupplier(request));
    }


    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER')")
    public SupplierResponse updateSupplier(@PathVariable UUID id, @Valid @RequestBody SupplierRequest request) {
        return supplierService.updateSupplier(id, request);
    }
}
