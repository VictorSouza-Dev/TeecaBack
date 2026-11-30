package model.dto.request.cart;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import model.dto.request.cart.RequestCartProductJson;

import java.util.List;

public record RequestCreateCartJson(
        @NotBlank
        @Size(max = 80)
        String name,
        @Size(max = 255)
        String description,
        List<@NotNull @Valid RequestCartProductJson> products
) {
}
