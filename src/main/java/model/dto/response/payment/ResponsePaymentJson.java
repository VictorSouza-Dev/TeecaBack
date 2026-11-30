package model.dto.response.payment;

import model.entity.enums.PaymentMethod;
import model.entity.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** @param paymentCode código fictício de PIX ou boleto, presente apenas enquanto pendente. */
public record ResponsePaymentJson(
        UUID publicId,
        UUID orderPublicId,
        PaymentMethod method,
        PaymentStatus status,
        BigDecimal amount,
        Instant createdAt,
        Instant paidAt,
        String transactionReference,
        String paymentCode,
        Instant refundedAt,
        String refundReason
) {
}
