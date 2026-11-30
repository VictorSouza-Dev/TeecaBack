package model.dto.request.cart;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import model.dto.request.cartProduct.RequestCartProductJson;

import java.util.List;

/**
 * Criação de carrinho. A lista de produtos é opcional: o carrinho pode nascer vazio
 * (página "Meus carrinhos") ou já com produtos (seletor de carrinho do catálogo).
 */
public record RequestCreateCartJson(
        @NotBlank
        @Size(max = 80)
        String name,
        @Size(max = 255)
        String description,
        List<@Valid RequestCartProductJson> products
) {
}
