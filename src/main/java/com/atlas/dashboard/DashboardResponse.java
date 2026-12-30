package com.atlas.dashboard;


public record DashboardResponse(

        long totalProducts,
        long totalCategories,
        Long totalSuppliers,
        Long totalUsers

) {
}
