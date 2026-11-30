package model.dto.response.admin;

import java.util.UUID;

public record ResponseAdminCartItemJson(
        UUID productPublicId,
        String productName,
        String imageUrl,
        double unitPrice,
        int quantity,
        int stock,
        double subtotal
) {
}
