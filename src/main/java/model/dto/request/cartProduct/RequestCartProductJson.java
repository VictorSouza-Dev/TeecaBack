package model.dto.request.cartProduct;

import java.util.UUID;

public record RequestCartProductJson(
        UUID productPublicId,
        Integer quantity
) {
}
