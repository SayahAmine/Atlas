package com.atlas.category.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.atlas.category.domain.Category;
import com.atlas.category.dto.CategoryRequest;
import com.atlas.category.dto.CategoryResponse;
import com.atlas.category.service.ICategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final ICategoryService categoryService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER','CASHIER','GUEST')")
    public ResponseEntity<List<Category>> findAll() {
        var categories = categoryService.findAll();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER','CASHIER','GUEST')")
    public ResponseEntity<Category> findById(@PathVariable UUID id) {
        var category = categoryService.findById(id);
        return ResponseEntity.ok(category);
    }

    @GetMapping("/top-level")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER','CASHIER','GUEST')")
    public ResponseEntity<List<Category>>findTopLevel() {
        var topLevel= categoryService.findTopLevel();
        return ResponseEntity.ok(topLevel);
    }


    // FIXED: was @RequestBody CategoryResponse - a response DTO shouldn't be
    // an input body. Now correctly takes CategoryRequest.
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER')")
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.createCategory(request));
    }

    // FIXED: was @PutMapping (no "/{id}"), so @PathVariable UUID id had nothing
    // to bind to. Now matches the pattern used by ProductController/SupplierController.
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER')")
    public CategoryResponse update(@PathVariable UUID id, @Valid @RequestBody CategoryRequest request) {
        return categoryService.updateCategory(id,request); //ASK MIKE!!!!

    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
