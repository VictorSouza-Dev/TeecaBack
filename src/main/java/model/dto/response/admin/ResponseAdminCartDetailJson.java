package model.dto.response.admin;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ResponseAdminCartDetailJson(
        UUID publicId,
        String name,
        String description,
        ResponseAdminCartOwnerJson owner,
        List<ResponseAdminCartItemJson> items,
        int totalItems,
        double totalPrice,
        Instant createdAt
) {
}
