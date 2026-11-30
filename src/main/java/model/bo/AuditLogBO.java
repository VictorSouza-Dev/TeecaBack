package model.bo;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.ObservesAsync;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.AuditLogDAO;
import model.entity.AuditLogEntity;

import java.time.Instant;
import java.util.UUID;

/** Gravação da auditoria. */
@ApplicationScoped
public class AuditLogBO {

    /** Metadados de uma requisição já respondida. */
    public record AccessEvent(
            UUID publicId,
            String httpMethod,
            String controller,
            String methodName,
            String endpoint,
            int statusCode,
            Instant accessedAt
    ) {
    }

    @Inject
    AuditLogDAO auditLogDAO;

    /**
     * Executado em uma worker thread depois que a resposta foi encerrada, em transação própria:
     * o rollback da requisição original não apaga o registro, e uma falha aqui não afeta o cliente.
     */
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
                .build());
    }

    private static String truncate(String value, int length) {
        return value.length() <= length ? value : value.substring(0, length);
    }
}
