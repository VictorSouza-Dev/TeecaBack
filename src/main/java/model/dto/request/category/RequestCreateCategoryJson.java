package model.dto.request.category;

import jakarta.validation.constraints.NotNull;

public record RequestCreateCategoryJson(
        @NotNull
        String name
) {
}
