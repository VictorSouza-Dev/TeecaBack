package model.dto.response.admin;

import java.time.Instant;
import java.util.UUID;

public record ResponseAdminCartSummaryJson(
        UUID publicId,
        String name,
        ResponseAdminCartOwnerJson owner,
        int totalItems,
        double totalPrice,
        Instant createdAt
) {
}
