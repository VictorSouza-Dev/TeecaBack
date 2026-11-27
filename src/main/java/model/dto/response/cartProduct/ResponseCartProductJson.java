package model.dto.response.cartProduct;

import model.dto.response.product.ResponseProductJson;

import java.util.UUID;

public record ResponseCartProductJson(
        UUID publicId,
        ResponseProductJson product,
        Integer quantity
) {
}
