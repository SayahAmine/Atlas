package com.atlas.product.service;

import com.atlas.product.domain.Product;
import com.atlas.product.dto.ProductRequest;
import com.atlas.product.dto.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface IProductService {

    /// GET METHODES
    Product findById(UUID id);
    Product findPBySku(String sku);
    Product findByBarCode(String bareCode);
    List<Product> findAll();
    Page<Product> findPage(String search, Pageable pageable);

    /// CREATE / UPDATE
    ProductResponse createProduct(ProductRequest request);
    ProductResponse updateProduct(UUID id, ProductRequest request);

    /// STATUS
    Product deactivate(UUID id);
    Product activate(UUID id);

    /// DELETE
    void delet(UUID id);
}
