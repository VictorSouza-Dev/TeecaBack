package model.dto.request.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequestForgotPasswordJson(
        @NotBlank(message = "O email é obrigatório")
        @Email(message = "O email é inválido")
        @Size(max = 255, message = "O email é inválido")
        String email
) {
}
