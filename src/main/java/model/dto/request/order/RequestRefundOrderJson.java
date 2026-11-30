package model.dto.request.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Estorno feito pela loja; o motivo fica registrado no pagamento e é exibido ao cliente. */
public record RequestRefundOrderJson(
        @NotBlank(message = "Informe o motivo do estorno.")
        @Size(max = 255, message = "O motivo deve ter no máximo 255 caracteres.")
        String reason
) {
}
