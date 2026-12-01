package model.dto.response.admin;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record ResponseAdminSalesJson(
        long totalOrders,
        long paidOrders,
        long awaitingOrders,
        long cancelledOrders,
        long refundedOrders,
        BigDecimal revenue,
        BigDecimal revenueLast30Days,
        BigDecimal averageTicket,
        BigDecimal awaitingAmount,
        BigDecimal refundedAmount,
        long unitsSold,
        List<ResponseBestSellerJson> bestSellers,
        List<ResponsePaymentMethodSalesJson> byPaymentMethod
) {
}
