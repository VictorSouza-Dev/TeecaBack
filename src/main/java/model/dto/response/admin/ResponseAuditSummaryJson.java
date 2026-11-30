package model.dto.response.admin;

import java.util.List;

public record ResponseAuditSummaryJson(
        long total,
        long successes,
        long failures,
        long distinctUsers,
        long anonymous,
        List<ResponseAuditStatusCountJson> byStatus
) {
}
