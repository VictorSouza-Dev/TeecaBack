package model.dto.request.coupon;

import jakarta.validation.constraints.NotNull;

public record RequestUpdateCouponStatusJson(
        @NotNull(message = "Informe a situação do cupom.")
        Boolean active
) {
}
