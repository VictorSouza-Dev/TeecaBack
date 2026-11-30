package model.dto.request.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequestLoginJson(
        @NotBlank(message = "O email é obrigatório")
        @Email(message = "O email é inválido")
        @Size(max = 255, message = "O email é inválido")
        String email,

        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 6, max = 255, message = "A senha deve ter de 6 a 255 caracteres")
        String password
) {
}
