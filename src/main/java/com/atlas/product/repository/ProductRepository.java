package com.atlas.product.repository;

import com.atlas.product.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {



    @Override
    @EntityGraph(attributePaths = {"category", "supplier"})
    List<Product> findAll();

    Optional<Product> findProductBySku(String sku);
    Optional<Product> findProductByBareCode(String bareCode);
    boolean findByCategoryId(UUID categoryId);

    @Query(
            value = """
        SELECT p FROM products p
        LEFT JOIN FETCH p.category c
        LEFT JOIN FETCH p.supplier s
        WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
           OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :search, '%'))
           OR LOWER(p.bareCode) LIKE LOWER(CONCAT('%', :search, '%'))
           OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))
           OR LOWER(s.companyName) LIKE LOWER(CONCAT('%', :search, '%'))
        """,
            countQuery = """
        SELECT COUNT(p) FROM products p
        LEFT JOIN p.category c
        LEFT JOIN p.supplier s
        WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
           OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :search, '%'))
           OR LOWER(p.bareCode) LIKE LOWER(CONCAT('%', :search, '%'))
           OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))
           OR LOWER(s.companyName) LIKE LOWER(CONCAT('%', :search, '%'))
        """
    )
    Page<Product> searchProducts(@Param("search") String search, Pageable pageable);
}