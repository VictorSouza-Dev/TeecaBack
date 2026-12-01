package model.dto.response.admin;

import java.math.BigDecimal;
import java.util.UUID;

public record ResponseBestSellerJson(UUID publicId, String name, long units, BigDecimal revenue) {
}
