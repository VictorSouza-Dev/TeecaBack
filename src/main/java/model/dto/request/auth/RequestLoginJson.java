package model.dto.request.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequestLoginJson(
        @NotBlank(message = "O email é obrigatório")
        @Email(message = "O email é inválido")
        String email,

        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 6, message = "A senha deve ter no minimo 6 caractres")
        String password
) {
}
