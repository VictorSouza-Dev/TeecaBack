package model.dto.response.order;

import java.math.BigDecimal;
import java.util.UUID;

public record ResponseCheckoutItemJson(
        UUID productPublicId,
        String productName,
        String imageUrl,
        BigDecimal unitPrice,
        int quantity,
        int stock,
        BigDecimal subtotal
) {
}
