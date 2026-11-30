package model.dto.request.cartProduct;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RequestCartProductJson(
        @NotNull
        UUID productPublicId,
        @NotNull
        @Min(1)
        Integer quantity
) {
}
