package model.dto.request.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequestChangePasswordJson(
        @NotBlank(message = "Informe a senha atual.")
        String currentPassword,

        @NotBlank(message = "Informe a nova senha.")
        @Size(min = 6, max = 72, message = "A nova senha deve ter de 6 a 72 caracteres.")
        String newPassword,

        @NotBlank(message = "Confirme a nova senha.")
        String confirmPassword
) {
}
