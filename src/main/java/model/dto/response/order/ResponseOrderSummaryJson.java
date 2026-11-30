package model.dto.response.order;

import model.entity.enums.OrderStatus;
import model.entity.enums.PaymentMethod;
import model.entity.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Linha do histórico de pedidos. Os campos de pagamento são os da tentativa mais recente. */
public record ResponseOrderSummaryJson(
        UUID publicId,
        Instant createdAt,
        OrderStatus status,
        BigDecimal total,
        int totalItems,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        Instant paidAt
) {
}
