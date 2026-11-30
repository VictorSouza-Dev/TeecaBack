package model.bo;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.CartDao;
import model.dao.ProductDAO;
import model.dto.request.cart.RequestAddProductCartJson;
import model.dto.request.cart.RequestCreateCartJson;
import model.dto.request.cart.RequestUpdateCartJson;
import model.dto.request.cartProduct.RequestCartProductJson;
import model.dto.request.cartProduct.RequestUpdateCartProductJson;
import model.dto.response.cart.ResponseCartJson;
import model.entity.CartEntity;
import model.entity.CartProductEntity;
import model.entity.ProductEntity;
import model.entity.UserEntity;
import model.mapper.CartMapper;
import model.security.token.parse.JwtTokenParser;
import shared.exceptions.exceptionsBase.ErrorOnValidationException;
import shared.exceptions.exceptionsBase.InvalidTokenException;
import shared.exceptions.exceptionsBase.NotFoundException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Regras do carrinho. O proprietário é sempre o usuário do token JWT: nenhum identificador
 * de usuário vindo da requisição é utilizado, e carrinhos de outros usuários são tratados
 * como inexistentes (404).
 */
@RequestScoped
public class CartBO {

    @Inject CartDao cartDao;
    @Inject JwtTokenParser token;
    @Inject CartMapper cartMapper;
    @Inject ProductDAO productDAO;

    public List<ResponseCartJson> getMyCarts() {
        var user = getAuthenticatedUser();

        return cartDao.getByUserId(user.getId())
                .stream()
                .map(cartMapper::toResponse)
                .toList();
    }

    public ResponseCartJson getById(UUID cartPublicId) {
        return cartMapper.toResponse(getOwnedCart(cartPublicId));
    }

    @Transactional
    public ResponseCartJson create(RequestCreateCartJson request) {
        var errors = new ArrayList<String>();

        var user = getAuthenticatedUser();
        var name = request.name().trim();

        validateUniqueName(user, name, null);

        // Agrupa itens repetidos do mesmo produto para não violar a unicidade (carrinho, produto)
        Map<UUID, Integer> quantitiesByProduct = new LinkedHashMap<>();
        var requestedProducts = request.products() != null ? request.products() : List.<RequestCartProductJson>of();
        for (RequestCartProductJson item : requestedProducts) {
            quantitiesByProduct.merge(item.productPublicId(), item.quantity(), Integer::sum);
        }

        Map<UUID, ProductEntity> productsByPublicId = quantitiesByProduct.isEmpty()
                ? Map.of()
                : productDAO.findByPublicIds(new ArrayList<>(quantitiesByProduct.keySet()))
                        .stream()
                        .collect(Collectors.toMap(ProductEntity::getPublicId, Function.identity()));

        var cart = cartMapper.toCart(request);
        cart.setName(name);
        cart.setDescription(normalizeDescription(request.description()));
        cart.setUser(user);

        quantitiesByProduct.forEach((productPublicId, quantity) -> {
            var product = productsByPublicId.get(productPublicId);

            if (product == null) {
                errors.add("Produto com o id: " + productPublicId + " não encontrado.");
                return;
            }

            if (quantity > product.getQuantity()) {
                errors.add("Quantidade em estoque menor do que a quantidade requerida para o produto: "
                        + product.getName());
                return;
            }

            var cartProduct = new CartProductEntity();
            cartProduct.setProduct(product);
            cartProduct.setQuantity(quantity);

            cart.addProduct(cartProduct);
        });

        if (!errors.isEmpty())
            throw new ErrorOnValidationException(errors);

        cartDao.save(cart);

        return cartMapper.toResponse(cart);
    }

    @Transactional
    public ResponseCartJson update(UUID cartPublicId, RequestUpdateCartJson request) {
        var cart = getOwnedCart(cartPublicId);
        var name = request.name().trim();

        validateUniqueName(cart.getUser(), name, cart.getPublicId());

        cart.setName(name);
        cart.setDescription(normalizeDescription(request.description()));

        return cartMapper.toResponse(cartDao.update(cart));
    }

    @Transactional
    public void delete(UUID cartPublicId) {
        // Os itens do carrinho são removidos em cascata (orphanRemoval)
        cartDao.delete(getOwnedCart(cartPublicId));
    }

    @Transactional
    public ResponseCartJson addProduct(RequestAddProductCartJson request) {
        var cart = getOwnedCart(request.cartPublicId());

        var product = productDAO.findByPublicId(request.productPublicId())
                .orElseThrow(() -> new NotFoundException("Produto não encontrado"));

        var existing = cart.findProduct(product.getPublicId());
        int desired = request.quantity() + (existing != null ? existing.getQuantity() : 0);

        if (desired > product.getQuantity())
            throw new ErrorOnValidationException(
                    List.of("Quantidade em estoque menor do que a quantidade requerida"));

        // Se o produto já está no carrinho, apenas soma a quantidade (sem duplicar a linha)
        if (existing != null) {
            existing.setQuantity(desired);
        } else {
            var cartProduct = new CartProductEntity();
            cartProduct.setProduct(product);
            cartProduct.setQuantity(request.quantity());
            cart.addProduct(cartProduct);
        }

        return cartMapper.toResponse(cartDao.update(cart));
    }

    /** Define a quantidade exata de um produto que já está no carrinho. */
    @Transactional
    public ResponseCartJson updateProductQuantity(
            UUID cartPublicId, UUID productPublicId, RequestUpdateCartProductJson request
    ) {
        var cart = getOwnedCart(cartPublicId);
        var item = getCartItem(cart, productPublicId);

        if (request.quantity() > item.getProduct().getQuantity())
            throw new ErrorOnValidationException(
                    List.of("Quantidade em estoque menor do que a quantidade requerida"));

        item.setQuantity(request.quantity());

        return cartMapper.toResponse(cartDao.update(cart));
    }

    @Transactional
    public ResponseCartJson removeProduct(UUID cartPublicId, UUID productPublicId) {
        var cart = getOwnedCart(cartPublicId);

        cart.removeItem(getCartItem(cart, productPublicId));

        return cartMapper.toResponse(cartDao.update(cart));
    }

    private CartEntity getOwnedCart(UUID cartPublicId) {
        var user = getAuthenticatedUser();

        return cartDao.findByPublicIdAndUserId(cartPublicId, user.getId())
                .orElseThrow(() -> new NotFoundException("Carrinho não encontrado."));
    }

    private CartProductEntity getCartItem(CartEntity cart, UUID productPublicId) {
        var item = cart.findProduct(productPublicId);

        if (item == null)
            throw new NotFoundException("Produto não encontrado neste carrinho.");

        return item;
    }

    private UserEntity getAuthenticatedUser() {
        var user = token.getUser();

        if (user == null)
            throw new InvalidTokenException();

        return user;
    }

    private void validateUniqueName(UserEntity user, String name, UUID ignoredCartPublicId) {
        if (cartDao.existsByUserIdAndName(user.getId(), name, ignoredCartPublicId))
            throw new ErrorOnValidationException(List.of("Você já possui um carrinho com esse nome."));
    }

    private String normalizeDescription(String description) {
        return description == null || description.isBlank() ? null : description.trim();
    }
}
