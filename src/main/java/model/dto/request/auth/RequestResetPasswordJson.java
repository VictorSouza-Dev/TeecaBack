package model.dto.request.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequestResetPasswordJson(
        @NotBlank(message = "O link de redefinição é inválido.")
        @Size(max = 100, message = "O link de redefinição é inválido.")
        String token,

        // O BCrypt considera apenas os primeiros 72 caracteres
        @NotBlank(message = "Informe a nova senha.")
        @Size(min = 6, max = 72, message = "A nova senha deve ter de 6 a 72 caracteres.")
        String newPassword,

        @NotBlank(message = "Confirme a nova senha.")
        String confirmPassword
) {
}
