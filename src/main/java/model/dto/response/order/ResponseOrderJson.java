package model.dto.response.order;

import model.dto.response.payment.ResponsePaymentJson;
import model.entity.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ResponseOrderJson(
        UUID publicId,
        Instant createdAt,
        OrderStatus status,
        BigDecimal subtotal,
        BigDecimal shippingFee,
        BigDecimal discount,
        BigDecimal total,
        String couponCode,
        int totalItems,
        List<ResponseOrderItemJson> items,
        List<ResponsePaymentJson> payments,
        boolean cancellableByCustomer,
        Instant cancellationDeadline
) {
}
