package model.dto.response.admin;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

/**
 * Indicadores de vendas. Faturamento é a soma dos pedidos pagos (com frete e já com descontos);
 * pedidos cancelados, estornados ou aguardando pagamento ficam de fora.
 */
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
