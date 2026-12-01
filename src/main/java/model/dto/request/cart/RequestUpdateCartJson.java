package model.dto.request.cart;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequestUpdateCartJson(
        @NotBlank
        @Size(max = 80)
        String name,
        @Size(max = 255)
        String description
) {
}
