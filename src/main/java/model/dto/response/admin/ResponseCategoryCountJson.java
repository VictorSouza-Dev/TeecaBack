package model.dto.response.admin;

import java.time.Instant;
import java.util.UUID;

public record ResponseCategoryCountJson(
        UUID publicId,
        String name,
        Instant createdAt,
        long productCount
) {
}
