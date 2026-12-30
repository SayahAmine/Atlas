package com.atlas.product.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.atlas.category.domain.Category;
import com.atlas.supplier.domaine.Supplier;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity(name="products")
@Table(
        name="PRODUCTS"
)
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @Column(nullable = false,unique = true,length = 50)
    private String sku;
    @Column(nullable = false,length = 100)
    private String bareCode;
    @Column(nullable = false)
    private String name;
    @Column(length = 2000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Enumerated(EnumType.STRING)
    private Unit unit;

    @Column(nullable = false)
    private Double costPrice;
    @Column(nullable = false)
    private Double sellingPrice;

    @Column(nullable = false)
    private Integer quantityInStock;
    @Column(nullable = false)
    private Integer minimumStock;
    @Column(nullable = false)
    private Integer maximumStock;

    private Boolean active = true;



    public enum Unit{
        PIECE,BOX,KG,LITER,OTHER
    }

}
