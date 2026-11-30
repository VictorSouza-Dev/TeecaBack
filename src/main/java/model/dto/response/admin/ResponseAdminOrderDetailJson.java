package model.dto.response.admin;

import model.dto.response.order.ResponseOrderItemJson;
import model.dto.response.payment.ResponsePaymentJson;
import model.entity.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ResponseAdminOrderDetailJson(
        UUID publicId,
        Instant createdAt,
        Instant updatedAt,
        OrderStatus status,
        ResponseAdminCartOwnerJson owner,
        BigDecimal subtotal,
        BigDecimal shippingFee,
        BigDecimal discount,
        BigDecimal total,
        String couponCode,
        int totalItems,
        List<ResponseOrderItemJson> items,
        List<ResponsePaymentJson> payments
) {
}
