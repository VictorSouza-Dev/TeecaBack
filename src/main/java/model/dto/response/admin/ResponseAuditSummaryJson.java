package model.dto.response.admin;

import java.util.List;

/** Totais de todos os registros que atendem aos filtros, não apenas os da página. */
public record ResponseAuditSummaryJson(
        long total,
        long successes,
        long failures,
        long distinctUsers,
        long anonymous,
        List<ResponseAuditStatusCountJson> byStatus
) {
}
