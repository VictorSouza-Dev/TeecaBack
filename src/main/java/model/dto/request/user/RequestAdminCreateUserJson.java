package model.dto.request.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import model.entity.enums.UserRole;

/**
 * Cadastro feito por um administrador, que escolhe o perfil da conta.
 * Separado de {@link RequestRegisterUserJson} de propósito: o cadastro público não pode aceitar "role".
 */
public record RequestAdminCreateUserJson(
        @NotBlank(message = "O nome não pode ser vazio.")
        @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres.")
        String name,
        @NotBlank(message = "O Email não pode ser vazio.")
        @Email(message = "O email digitado é invalido.")
        @Size(max = 255, message = "O e-mail deve ter no máximo 255 caracteres.")
        String email,
        @NotBlank(message = "A senha é obrigatorio.")
        @Size(min = 6, max = 72, message = "A senha deve ter de 6 a 72 caracteres.")
        String password,
        @NotNull(message = "Informe o perfil do usuário: USER ou ADMIN.")
        UserRole role
) {}
