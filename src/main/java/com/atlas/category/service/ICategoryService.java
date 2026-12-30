package com.atlas.category.service;

import jakarta.validation.Valid;
import com.atlas.category.domain.Category;
import com.atlas.category.dto.CategoryRequest;
import com.atlas.category.dto.CategoryResponse;

import java.util.List;
import java.util.UUID;

public interface ICategoryService {

    Category findById(UUID id);
    List<Category> findAll();
    List<Category> findTopLevel();

    CategoryResponse createCategory(@Valid CategoryRequest request);
    CategoryResponse updateCategory(UUID id, CategoryRequest request);

    void deleteCategory(UUID id);
}