package model.dto.response.admin;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ResponseAdminUserDetailJson(
        UUID publicId,
        String name,
        String email,
        String phone,
        String role,
        boolean active,
        Instant createdAt,
        Instant updatedAt,
        long favoriteCount,
        List<ResponseAdminCartSummaryJson> carts
) {
}
