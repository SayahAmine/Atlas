package com.atlas.product.controller;


import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.atlas.product.domain.Product;
import com.atlas.product.dto.ProductRequest;
import com.atlas.product.dto.ProductResponse;
import com.atlas.product.service.IProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final IProductService productService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER','CASHIER','GUEST')")
    public ResponseEntity<Page<Product>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String search) {
        var pageable = PageRequest.of(Math.max(0, page), 20, Sort.by("name").ascending());
        var products = productService.findPage(search, pageable);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER','CASHIER','GUEST')")
    public ResponseEntity<Product> findById(@PathVariable UUID id) {
        var product = productService.findById(id);
        return ResponseEntity.ok(product);
    }

    @GetMapping("/sku/{sku}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER','CASHIER','GUEST')")
    public ResponseEntity<Product> findBySku(@PathVariable String sku) {
        var product = productService.findPBySku(sku);
        return ResponseEntity.ok(product);
    }

    @GetMapping("/barcode/{barcode}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER','CASHIER','GUEST')")
    public ResponseEntity<Product> findByBarcode(@PathVariable String barcode) {

        var product = productService.findByBarCode(barcode);
        return ResponseEntity.ok(product);
    }

    @PostMapping
    @Transactional
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER')")
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(request));
    }

    @PutMapping("/{id}")
    @Transactional
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER')")
    public ResponseEntity<ProductResponse> update(@PathVariable UUID id,@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.updateProduct(id,request));
    }

    //Ask mike
    @PatchMapping("/{id}/deactivate")
    @Transactional
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER')")
    public Product deactivate(@PathVariable UUID id) {
        return productService.deactivate(id);
    }

    @PatchMapping("/{id}/activate")
    @Transactional
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER')")
    public Product activate(@PathVariable UUID id) {
        return productService.activate(id);
    }

}
