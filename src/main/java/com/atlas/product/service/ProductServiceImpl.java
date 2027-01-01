package com.atlas.product.service;


import lombok.RequiredArgsConstructor;
import com.atlas.category.domain.Category;
import com.atlas.category.repository.CategoryRepository;
import com.atlas.product.domain.Product;
import com.atlas.product.dto.ProductMapper;
import com.atlas.product.dto.ProductRequest;
import com.atlas.product.dto.ProductResponse;
import com.atlas.product.repository.ProductRepository;
import com.atlas.product.service.IProductService;
import com.atlas.supplier.domaine.Supplier;
import com.atlas.supplier.repository.SupplierRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements IProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    private static final int MAX_SKU_ATTEMPTS = 10;

    ///FIND METHODS - everyone with an account can read the catalog
    @Override
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER','CASHIER','GUEST')")
    public Product findById(UUID id){
        return productRepository.findById(id).orElseThrow(() ->
                new RuntimeException("product not found with id " + id));
    }

    @Override
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER','CASHIER','GUEST')")
    public Product findPBySku(String sku) {
        return productRepository.findProductBySku(sku).orElseThrow(() ->
                new RuntimeException("product not found with id " + sku));
    }

    @Override
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER','CASHIER','GUEST')")
    public Product findByBarCode(String bareCode) {
        return productRepository.findProductByBareCode(bareCode).orElseThrow(() ->
                new RuntimeException("product not found with bareCode " + bareCode));
    }

    @Override
//    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER','CASHIER','GUEST')")
    public List<Product> findAll(){
        return productRepository.findAll();
    }

    @Override
    public Page<Product> findPage(String search, Pageable pageable){
        if (search == null || search.isBlank()) {
            return productRepository.findAll(pageable);
        }
        return productRepository.searchProducts(search.trim(), pageable);
    }

    ///CREATE METHOD - only roles that manage inventory can write
    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER')")
    public ProductResponse createProduct(ProductRequest request){
        Category category = categoryRepository.findById(request.categoryId()).orElseThrow(() ->
                new RuntimeException("category not found with id " + request.categoryId()));

        Supplier supplier = supplierRepository.findById(request.supplierId()).orElseThrow(() ->
                new RuntimeException("supplier not found with id " + request.supplierId()));

        Product product = new Product();
        product.setSku(generateSku(category));
        product.setBareCode(request.bareCode());
        product.setName(request.name());
        product.setDescription(request.description());
        product.setCategory(category);
        product.setSupplier(supplier);
        product.setUnit(request.unit());
        product.setCostPrice(request.costPrice());
        product.setSellingPrice(request.sellingPrice());
        product.setQuantityInStock(request.quantityInStock());
        product.setMinimumStock(request.minimumStock());
        product.setMaximumStock(request.maximumStock());
        product.setActive(true);

        Product saved = save(product);
        return ProductMapper.toResponse(saved);
    }

    ///UPDATE METHOD
    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER')")
    public ProductResponse updateProduct(UUID id, ProductRequest request) {
        Product product = findByIdInternal(id);

        Category category = categoryRepository.findById(request.categoryId()).orElseThrow(() ->
                new RuntimeException("category not found with id " + request.categoryId()));

        Supplier supplier = supplierRepository.findById(request.supplierId()).orElseThrow(() ->
                new RuntimeException("supplier not found with id " + request.supplierId()));

        product.setBareCode(request.bareCode());
        product.setName(request.name());
        product.setDescription(request.description());
        product.setCategory(category);
        product.setSupplier(supplier);
        product.setUnit(request.unit());
        product.setCostPrice(request.costPrice());
        product.setSellingPrice(request.sellingPrice());
        product.setQuantityInStock(request.quantityInStock());
        product.setMinimumStock(request.minimumStock());
        product.setMaximumStock(request.maximumStock());

        Product saved = save(product);
        return ProductMapper.toResponse(saved);
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER')")
    public Product deactivate(UUID id){
        Product product = findByIdInternal(id);
        product.setActive(false);
        return productRepository.save(product);
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER')")
    public Product activate(UUID id){
        Product product = findByIdInternal(id);
        product.setActive(true);
        return productRepository.save(product);
    }

    //MUST BE CHEKCED FOR BETTER METHODE
    //might be deleted to avoid losing product data and use deactivate methode
    @Transactional
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public void delet(UUID id){
        Product product = findByIdInternal(id);
        productRepository.delete(product);
    }

    /**
     * Internal lookup without its own @PreAuthorize, so methods above that
     * are already secured (createProduct, deactivate, etc.) aren't blocked
     * a second time by findById's separate, differently-scoped check.
     */
    private Product findByIdInternal(UUID id) {
        return productRepository.findById(id).orElseThrow(() ->
                new RuntimeException("product not found with id " + id));
    }

    ///SAVE METHOD
    public Product save(Product product) {
        Product saved = productRepository.save(product);
        // Reload to get eager associations
        UUID savedId = saved.getId();
        if (savedId == null) {
            throw new IllegalStateException("Saved product has no ID");
        }
        return findByIdInternal(savedId);
    }

    ///Gnerating SKU
    public String generateSku(Category category){

        String prefix = "PRD";
        if (category != null && category.getName() != null) {
            String cleaned = category.getName().replaceAll("[^A-Za-z]", "").toUpperCase();
            if (!cleaned.isBlank()) {
                prefix = cleaned.length() > 3 ? cleaned.substring(0, 3) : cleaned;
            }
        }

        long baseSequence = productRepository.count() + 1;
        for (int attempt = 0; attempt < MAX_SKU_ATTEMPTS; attempt++) {
            String candidate = String.format("%s-%06d", prefix, baseSequence + attempt);
            if (productRepository.findProductBySku(candidate).isEmpty()) {
                return candidate;
            }
        }

        // Fallback: guarantees uniqueness even if the sequence-based attempts all collided
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }


}