package model.dto.response.admin;

import java.util.List;

public record ResponseAuditLogPageJson(
        List<ResponseAuditLogJson> items,
        int page,
        int size,
        long totalItems,
        long totalPages
) {
}
