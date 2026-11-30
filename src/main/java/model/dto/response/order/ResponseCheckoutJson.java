package model.dto.response.order;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Revisão de um carrinho antes da compra, com os valores calculados pelo backend.
 *
 * @param freeShippingFrom subtotal a partir do qual o frete é grátis; null se não houver frete grátis.
 * @param issues           motivos que impedem a confirmação (carrinho vazio, falta de estoque).
 * @param couponCode       cupom aplicado ao desconto; null se nenhum foi aplicado.
 * @param couponError      por que o cupom informado foi recusado; não impede a compra sem ele.
 */
public record ResponseCheckoutJson(
        UUID cartPublicId,
        String cartName,
        List<ResponseCheckoutItemJson> items,
        int totalItems,
        BigDecimal subtotal,
        BigDecimal shippingFee,
        BigDecimal freeShippingFrom,
        BigDecimal discount,
        BigDecimal total,
        boolean canCheckout,
        List<String> issues,
        String couponCode,
        String couponError
) {
}
