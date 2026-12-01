package model.dto.response.admin;

import java.util.UUID;

public record ResponseAdminCartOwnerJson(
        UUID publicId,
        String name,
        String email,
        boolean active
) {
}
