package model.dto.request.order;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record RequestCreateOrderJson(
        @NotNull
        UUID cartPublicId,

        @NotNull
        @PositiveOrZero(message = "O total informado é inválido.")
        BigDecimal expectedTotal,

        @Size(max = 30, message = "Cupom inválido.")
        String couponCode
) {
}
