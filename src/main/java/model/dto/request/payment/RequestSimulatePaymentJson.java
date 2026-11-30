package model.dto.request.payment;

import jakarta.validation.constraints.NotNull;
import model.entity.enums.PaymentStatus;

public record RequestSimulatePaymentJson(
        @NotNull
        PaymentStatus result
) {
}
