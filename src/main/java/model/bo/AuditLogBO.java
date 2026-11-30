package model.bo;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.ObservesAsync;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.AuditLogDAO;
import model.entity.AuditLogEntity;

import java.time.Instant;
import java.util.UUID;

@ApplicationScoped
public class AuditLogBO {

    public record AccessEvent(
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

    @Inject
    AuditLogDAO auditLogDAO;

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    void record(@ObservesAsync AccessEvent access) {
        auditLogDAO.save(AuditLogEntity.builder()
                .publicId(access.publicId())
                .httpMethod(truncate(access.httpMethod(), AuditLogEntity.HTTP_METHOD_LENGTH))
                .controller(access.controller())
                .methodName(access.methodName())
                .endpoint(truncate(access.endpoint(), AuditLogEntity.ENDPOINT_LENGTH))
                .statusCode(access.statusCode())
                .accessedAt(access.accessedAt())
                .clientIp(truncate(access.clientIp(), AuditLogEntity.CLIENT_IP_LENGTH))
                .queryString(truncate(access.queryString(), AuditLogEntity.QUERY_STRING_LENGTH))
                .requestHeaders(access.requestHeaders())
                .requestPayload(access.requestPayload())
                .build());
    }

    private static String truncate(String value, int length) {
        return value == null || value.length() <= length ? value : value.substring(0, length);
    }
}
