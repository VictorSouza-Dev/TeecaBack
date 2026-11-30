package model.dto.response.admin;

import java.time.Instant;
import java.util.UUID;

public record ResponseAdminUserJson(
        UUID publicId,
        String name,
        String email,
        String phone,
        String role,
        boolean active,
        Instant createdAt,
        long cartCount
) {
}
