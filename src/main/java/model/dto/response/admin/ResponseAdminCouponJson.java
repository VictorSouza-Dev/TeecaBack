package model.dto.response.admin;

import model.entity.enums.CouponType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * @param uses       usos que contam para o limite (pedidos aguardando pagamento ou pagos).
 * @param orderCount pedidos que citam o cupom em qualquer status; só sem nenhum ele pode ser excluído.
 */
public record ResponseAdminCouponJson(
        UUID publicId,
        String code,
        CouponType discountType,
        BigDecimal discountValue,
        BigDecimal minSubtotal,
        LocalDate validUntil,
        Integer maxUses,
        boolean oncePerUser,
        boolean active,
        boolean expired,
        long uses,
        long orderCount,
        Instant createdAt
) {
}
