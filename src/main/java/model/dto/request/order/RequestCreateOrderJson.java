package model.dto.request.order;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Confirmação de um pedido a partir de um carrinho.
 *
 * @param expectedTotal total que o usuário viu na revisão. Não entra em nenhum cálculo: serve
 *                      apenas para recusar o pedido caso os valores tenham mudado nesse meio tempo.
 * @param couponCode    cupom a aplicar (opcional).
 */
public record RequestCreateOrderJson(
        @NotNull
        UUID cartPublicId,

        @NotNull
        BigDecimal expectedTotal,

        @Size(max = 30, message = "Cupom inválido.")
        String couponCode
) {
}
