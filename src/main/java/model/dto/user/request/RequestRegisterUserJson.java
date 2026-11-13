package model.dto.user.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequestRegisterUserJson(
        @NotBlank(message = "O nome não pode ser vazio.")
        String name,
        @NotBlank(message = "O Email não pode ser vazio.")
        @Email(message = "O email digitado é invalido.")
        String email,
        @NotBlank(message = "A senha é obrigatorio.")
        @Size(min = 6, message = "A senha deve ter no minimo 6 caracteres.")
        String password
) {}
