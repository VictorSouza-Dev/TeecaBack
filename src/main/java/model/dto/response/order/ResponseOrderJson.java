package model.dto.response.order;

import model.dto.response.payment.ResponsePaymentJson;
import model.entity.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Detalhes de um pedido; os pagamentos vêm do mais antigo para o mais recente.
 *
 * @param cancellableByCustomer se o cliente pode cancelar agora (um pedido pago é estornado).
 * @param cancellationDeadline  prazo para cancelar um pedido pago; null nos demais.
 */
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
