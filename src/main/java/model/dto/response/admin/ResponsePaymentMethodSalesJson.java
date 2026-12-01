package model.dto.response.admin;

import model.entity.enums.PaymentMethod;

import java.math.BigDecimal;

public record ResponsePaymentMethodSalesJson(PaymentMethod method, long payments, BigDecimal revenue) {
}
