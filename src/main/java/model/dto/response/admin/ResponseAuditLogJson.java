package model.dto.response.admin;

import java.time.Instant;
import java.util.UUID;

/** Um registro de auditoria. {@code publicId} é o do usuário e é nulo em acessos anônimos. */
public record ResponseAuditLogJson(
        UUID publicId,
        String httpMethod,
        String controller,
        String methodName,
        String endpoint,
        int statusCode,
        Instant accessedAt
) {
}
