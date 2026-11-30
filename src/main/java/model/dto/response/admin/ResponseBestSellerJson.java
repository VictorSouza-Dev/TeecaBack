package model.dto.response.admin;

import java.math.BigDecimal;
import java.util.UUID;

/** @param revenue soma dos itens em pedidos pagos, sem frete e sem descontos. */
public record ResponseBestSellerJson(UUID publicId, String name, long units, BigDecimal revenue) {
}
