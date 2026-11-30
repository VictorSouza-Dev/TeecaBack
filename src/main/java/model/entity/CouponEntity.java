package model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import model.entity.base.BaseEntity;
import model.entity.enums.CouponType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;

/** Cupom de desconto informado no checkout. O desconto vale sobre os produtos, nunca sobre o frete. */
@Entity
@Table(name = "tbcoupon", uniqueConstraints = @UniqueConstraint(name = "uk_coupon_code", columnNames = "code"))
@Getter @Setter
public class CouponEntity extends BaseEntity {

    @Column(nullable = false, length = 30)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CouponType discountType;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal discountValue;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal minSubtotal;

    /** Último dia em que o cupom vale; null = sem validade. */
    private LocalDate validUntil;

    /** Limite total de usos; null = ilimitado. */
    private Integer maxUses;

    @Column(nullable = false)
    private boolean oncePerUser;

    @Column(nullable = false)
    private boolean active;

    public boolean isExpired() {
        return validUntil != null && LocalDate.now().isAfter(validUntil);
    }

    /** Os códigos não diferenciam maiúsculas de minúsculas. */
    public static String normalizeCode(String code) {
        return code == null || code.isBlank() ? null : code.trim().toUpperCase(Locale.ROOT);
    }
}
