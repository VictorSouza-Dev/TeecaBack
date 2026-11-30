package model.dto.request.cart;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RequestUpdateCartProductJson(
        @NotNull
        @Min(1)
        Integer quantity
) {
}
