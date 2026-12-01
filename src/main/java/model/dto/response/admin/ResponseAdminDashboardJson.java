package model.dto.response.admin;

import lombok.Builder;

import java.util.List;

@Builder
public record ResponseAdminDashboardJson(
        long totalProducts,
        long totalStockUnits,
        double totalStockValue,
        long outOfStockProducts,
        long lowStockProductCount,
        int lowStockThreshold,
        long totalCategories,
        long totalUsers,
        long activeUsers,
        long adminUsers,
        long totalCarts,
        long cartsWithItems,
        long totalCartUnits,
        long totalFavorites,
        List<ResponseAdminProductSummaryJson> recentProducts,
        List<ResponseAdminProductSummaryJson> lowStockProducts,
        List<ResponseCategoryCountJson> productsByCategory,
        List<ResponseFavoriteCountJson> mostFavorited,
        ResponseAdminSalesJson sales
) {
}
