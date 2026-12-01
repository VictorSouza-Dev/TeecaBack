package model.dto.response.admin;

import java.time.Instant;
import java.util.UUID;

public record ResponseAuditLogJson(
        UUID publicId,
        String httpMethod,
        String controller,
        String methodName,
        String endpoint,
        int statusCode,
        Instant accessedAt,
        String clientIp,
        String queryString,
        String requestHeaders,
        String requestPayload
) {
}
