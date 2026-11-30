package model.dto.response.order;

import java.math.BigDecimal;
import java.util.UUID;

/** Nome e preço unitário são os do momento da compra. */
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
