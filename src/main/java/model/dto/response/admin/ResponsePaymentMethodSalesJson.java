package model.dto.response.admin;

import model.entity.enums.PaymentMethod;

import java.math.BigDecimal;

/** Pagamentos aprovados (e não estornados) por forma de pagamento. */
public record ResponsePaymentMethodSalesJson(PaymentMethod method, long payments, BigDecimal revenue) {
}
