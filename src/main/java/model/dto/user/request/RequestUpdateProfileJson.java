package model.dto.user.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Dados que o próprio usuário pode alterar. Não há identificador: o usuário é sempre o do token.
 * A senha atual só é exigida quando o e-mail (usado no login) muda.
 */
public record RequestUpdateProfileJson(
        @NotBlank(message = "O nome não pode ser vazio.")
        @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres.")
        String name,

        @NotBlank(message = "O e-mail não pode ser vazio.")
        @Email(message = "O e-mail digitado é inválido.")
        @Size(max = 255, message = "O e-mail deve ter no máximo 255 caracteres.")
        String email,

        @Pattern(regexp = "^$|^[0-9()+ -]{8,20}$",
                message = "Informe um telefone válido, com 8 a 20 caracteres.")
        String phone,

        String currentPassword
) {
}
