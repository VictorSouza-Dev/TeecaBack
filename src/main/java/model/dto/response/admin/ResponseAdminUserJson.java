package model.dto.response.admin;

import java.time.Instant;
import java.util.UUID;

/** Dados de uma conta visíveis ao administrador. Nunca inclui a senha nem o hash. */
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
