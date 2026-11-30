package model.dto.request.coupon;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import model.entity.enums.CouponType;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Criação ou edição de um cupom.
 *
 * @param minSubtotal opcional (0).
 * @param validUntil  opcional: sem validade.
 * @param maxUses     opcional: sem limite.
 * @param oncePerUser opcional (verdadeiro).
 * @param active      opcional na criação (verdadeiro).
 */
public record RequestCouponJson(
        @NotNull(message = "Informe o código do cupom.")
        @Pattern(regexp = "\\s*[A-Za-z0-9_-]{3,30}\\s*",
                message = "O código deve ter de 3 a 30 letras, números, hífen ou sublinhado.")
        String code,

        @NotNull(message = "Informe o tipo de desconto.")
        CouponType discountType,

        @NotNull(message = "Informe o valor do desconto.")
        @DecimalMin(value = "0.01", message = "O desconto deve ser maior do que zero.")
        @Digits(integer = 8, fraction = 2, message = "O desconto aceita até duas casas decimais.")
        BigDecimal discountValue,

        @DecimalMin(value = "0", message = "O subtotal mínimo não pode ser negativo.")
        @Digits(integer = 8, fraction = 2, message = "O subtotal mínimo aceita até duas casas decimais.")
        BigDecimal minSubtotal,

        LocalDate validUntil,

        @Min(value = 1, message = "O limite de usos deve ser ao menos 1.")
        Integer maxUses,

        Boolean oncePerUser,

        Boolean active
) {
}
