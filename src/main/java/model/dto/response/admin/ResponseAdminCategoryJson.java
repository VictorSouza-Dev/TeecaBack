package model.dto.response.admin;

import model.dto.response.product.ResponseProductJson;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ResponseAdminCategoryJson(
        UUID publicId,
        String name,
        Instant createdAt,
        List<ResponseProductJson> products
) {
}
