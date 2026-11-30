package model.dto.request.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequestRefundOrderJson(
        @NotBlank(message = "Informe o motivo do estorno.")
        @Size(max = 255, message = "O motivo deve ter no máximo 255 caracteres.")
        String reason
) {
}
