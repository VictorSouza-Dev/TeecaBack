package model.dto.response.admin;

import model.entity.enums.OrderStatus;
import model.entity.enums.PaymentMethod;
import model.entity.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Os campos de pagamento são os da tentativa mais recente. */
public record ResponseAdminOrderSummaryJson(
        UUID publicId,
        Instant createdAt,
        OrderStatus status,
        ResponseAdminCartOwnerJson owner,
        BigDecimal total,
        int totalItems,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        Instant paidAt
) {
}
