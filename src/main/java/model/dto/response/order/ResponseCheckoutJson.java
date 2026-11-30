package model.dto.response.order;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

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
