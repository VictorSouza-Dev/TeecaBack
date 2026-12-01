package model.dto.response.admin;

import java.time.Instant;
import java.util.UUID;

public record ResponseAdminProductSummaryJson(
        UUID publicId,
        String name,
        double price,
        int quantity,
        Instant createdAt
) {
}
