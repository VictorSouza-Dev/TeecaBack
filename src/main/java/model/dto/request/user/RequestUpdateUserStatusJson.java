package model.dto.request.user;

import jakarta.validation.constraints.NotNull;

public record RequestUpdateUserStatusJson(
        @NotNull(message = "Informe se a conta deve ficar ativa.")
        Boolean active
) {
}
