package model.dto.response.order;

import java.math.BigDecimal;
import java.util.UUID;

public record ResponseOrderItemJson(
        UUID publicId,
        UUID productPublicId,
        String productName,
        String imageUrl,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal subtotal
) {
}
