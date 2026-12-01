package model.dto.request.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequestCreateCategoryJson(
        @NotBlank(message = "O nome da categoria é obrigatório.")
        @Size(max = 80, message = "O nome da categoria deve ter no máximo 80 caracteres.")
        String name
) {
}
