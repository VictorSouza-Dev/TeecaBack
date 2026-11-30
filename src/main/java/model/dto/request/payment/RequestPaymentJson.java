package model.dto.request.payment;

import jakarta.validation.constraints.NotNull;
import model.entity.enums.PaymentMethod;
import model.entity.enums.PaymentStatus;

/**
 * Pagamento de um pedido. O valor não é informado: é sempre o total do pedido.
 *
 * @param simulatedResult obrigatório no cartão de crédito (resposta fictícia desejada);
 *                        PIX e boleto sempre começam pendentes.
 */
public record RequestPaymentJson(
        @NotNull
        PaymentMethod method,

        PaymentStatus simulatedResult
) {
}
