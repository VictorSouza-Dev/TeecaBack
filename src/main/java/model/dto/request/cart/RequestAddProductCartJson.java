package model.dto.request.cart;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RequestAddProductCartJson(
    @NotNull
    UUID cartPublicId,

    @NotNull
    UUID productPublicId,

    @NotNull
    @Min(1)
    Integer quantity
)
{}
