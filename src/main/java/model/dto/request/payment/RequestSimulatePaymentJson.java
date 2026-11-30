package model.dto.request.payment;

import jakarta.validation.constraints.NotNull;
import model.entity.enums.PaymentStatus;

/** Resposta fictícia (APROVADO ou RECUSADO) para uma cobrança pendente. */
public record RequestSimulatePaymentJson(
        @NotNull
        PaymentStatus result
) {
}
