package model.dto.request.payment;

import jakarta.validation.constraints.NotNull;
import model.entity.enums.PaymentMethod;
import model.entity.enums.PaymentStatus;

public record RequestPaymentJson(
        @NotNull
        PaymentMethod method,

        PaymentStatus simulatedResult
) {
}
