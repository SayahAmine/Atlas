package com.atlas.category.service;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.atlas.category.domain.Category;
import com.atlas.category.dto.CategoryMapper;
import com.atlas.category.dto.CategoryRequest;
import com.atlas.category.dto.CategoryResponse;
import com.atlas.category.repository.CategoryRepository;
import com.atlas.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryServiceImpl implements ICategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Override
    public Category findById(UUID id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found: " + id));
    }

    @Override
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    @Override
    public List<Category> findTopLevel() {
        return categoryRepository.findByParentIsNull();
    }

    @Override
    @Transactional
    public CategoryResponse createCategory(@Valid  CategoryRequest request) {
        Category category = new Category();
        category.setName(request.name());
        category.setDescription(request.description());
        if (request.parentId() != null) {
            category.setParent(findById(request.parentId()));
        }

        Category saved = categoryRepository.save(category);
        return CategoryMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(UUID id, CategoryRequest request) {
        Category category = findById(id);
        category.setName(request.name());
        category.setDescription(request.description());

        if (request.parentId() != null) {
            if (request.parentId().equals(id)) {
                throw new IllegalArgumentException("A category cannot be its own parent");
            }
            Category newParent = findById(request.parentId());
            if (isDescendant(category, newParent)) {
                throw new IllegalArgumentException(
                        "Cannot set parent: " + newParent.getName() + " is a descendant of this category");
            }
            category.setParent(newParent);
        } else {
            category.setParent(null);
        }

        Category saved = categoryRepository.save(category);
        return CategoryMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteCategory(UUID id) {
        Category category = findById(id);

        if (productRepository.findByCategoryId(id)) {
            throw new IllegalStateException(
                    "Cannot delete category because it is assigned to one or more products."
            );
        }

        if (!category.getChildren().isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete category because it has subcategories."
            );
        }

        categoryRepository.delete(category);
    }

    /**
     * Checks if `category` exists in the ancestor chain of `candidate`.
     * Prevents assigning a parent that would create a cycle
     * (e.g. making your grandchild your parent).
     */
    private boolean isDescendant(Category category, Category candidate) {
        Category current = candidate.getParent();
        while (current != null) {
            if (current.getId().equals(category.getId())) {
                return true;
            }
            current = current.getParent();
        }
        return false;
    }
}