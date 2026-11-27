package model.dto.response.cart;

import model.dto.response.cartProduct.ResponseCartProductJson;
import java.util.List;
import java.util.UUID;

public record ResponseCartJson(
        UUID publicId,
        String name,
        String description,
        List<ResponseCartProductJson> products
) {
}
