package com.atlas.dashboard;

import lombok.RequiredArgsConstructor;
import com.atlas.User.service.IUserService;
import com.atlas.category.service.ICategoryService;
import com.atlas.dashboard.DashboardResponse;
import com.atlas.product.service.IProductService;
import com.atlas.supplier.service.ISupplierService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;


@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final IProductService productService;
    private final ICategoryService categoryService;
    private final ISupplierService supplierService;
    private final IUserService userService;

    @GetMapping
    public DashboardResponse summary(Authentication authentication) {
        Set<String> authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(java.util.stream.Collectors.toSet());

        boolean canSeeSuppliers = authorities.contains("ROLE_SUPER_ADMIN")
                || authorities.contains("ROLE_ADMIN")
                || authorities.contains("ROLE_INVENTORY_MANAGER");

        boolean canSeeUsers = authorities.contains("ROLE_SUPER_ADMIN")
                || authorities.contains("ROLE_ADMIN");

        long totalProducts = productService.findAll().size();
        long totalCategories = categoryService.findAll().size();
        Long totalSuppliers = canSeeSuppliers ? (long) supplierService.findAll().size() : null;
        Long totalUsers = canSeeUsers ? (long) userService.findAll().size() : null;

        return new DashboardResponse(totalProducts, totalCategories, totalSuppliers, totalUsers);
    }
}
