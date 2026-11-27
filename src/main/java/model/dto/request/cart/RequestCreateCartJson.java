package model.dto.request.cart;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import model.dto.request.cartProduct.RequestCartProductJson;

import java.util.List;

public record RequestCreateCartJson(
        @NotBlank
        String name,
        @NotBlank
        String description,
        @NotEmpty
        List<RequestCartProductJson> products
) {
}
